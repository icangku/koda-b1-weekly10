package koda.helpdesk.ticket.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import koda.helpdesk.category.entity.Category;
import koda.helpdesk.category.repository.CategoryRepository;
import koda.helpdesk.config.TicketProperties;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.team.entity.SupportTeam;
import koda.helpdesk.team.repository.SupportTeamMemberRepository;
import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketActionRequest;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.entity.Ticket;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.model.TicketType;
import koda.helpdesk.ticket.repository.TicketHistoryRepository;
import koda.helpdesk.ticket.repository.TicketRepository;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {

  @Mock
  private TicketRepository ticketRepository;
  @Mock
  private CategoryRepository categoryRepository;
  @Mock
  private UserRepository userRepository;
  @Mock
  private SupportTeamMemberRepository teamMemberRepository;
  @Mock
  private TicketHistoryRepository ticketHistoryRepository;
  @Mock
  private TicketProperties ticketProperties;

  @InjectMocks
  private TicketServiceImpl ticketService;

  private User requester;
  private SupportTeam itTeam;
  private Category networkCategory;

  @BeforeEach
  void setUp() {
    requester = User.builder().id(1L).username("budi").fullName("Budi").isActive(true).build();
    itTeam = SupportTeam.builder().id(10L).code("IT-INFRA").name("IT Infrastructure").isActive(true).build();
    networkCategory = Category.builder().id(100L).name("Network").supportTeam(itTeam).isActive(true).build();
  }

  @Test
  void create_shouldAutoRouteToCategorySupportTeamAndSetStatusOpen() {
    CreateTicketRequest req = new CreateTicketRequest(
        "WiFi down in floor 3", "Cannot connect since 9 AM", 100L, TicketType.INCIDENT, TicketPriority.HIGH);

    when(userRepository.findByUsername("budi")).thenReturn(Optional.of(requester));
    when(categoryRepository.findById(100L)).thenReturn(Optional.of(networkCategory));
    when(ticketProperties.codePrefix()).thenReturn("TKT");
    when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> {
      Ticket t = inv.getArgument(0);
      t.setId(50L);
      return t;
    });

    TicketResponse response = ticketService.create(req, "budi");

    assertThat(response.status()).isEqualTo(TicketStatus.OPEN);
    assertThat(response.supportTeamId()).isEqualTo(10L);
    verify(ticketHistoryRepository, times(1)).save(any());
  }

  @Test
  void hold_shouldThrowWhenVersionMismatch() {
    User agent = User.builder().id(2L).username("agent1").isActive(true).build();
    Ticket ticket = Ticket.builder()
        .id(50L).status(TicketStatus.IN_PROGRESS).assignee(agent).version(2L).build();

    when(userRepository.findByUsername("agent1")).thenReturn(Optional.of(agent));
    when(ticketRepository.findById(50L)).thenReturn(Optional.of(ticket));

    TicketActionRequest staleReq = new TicketActionRequest(1L, "Waiting for vendor");

    assertThatThrownBy(() -> ticketService.hold(50L, staleReq, "agent1"))
        .isInstanceOf(ObjectOptimisticLockingFailureException.class);
  }

  @Test
  void resolve_shouldThrowWhenReasonIsBlank() {
    User agent = User.builder().id(2L).username("agent1").isActive(true).build();
    Ticket ticket = Ticket.builder()
        .id(50L).status(TicketStatus.IN_PROGRESS).assignee(agent).version(1L).build();

    when(userRepository.findByUsername("agent1")).thenReturn(Optional.of(agent));
    when(ticketRepository.findById(50L)).thenReturn(Optional.of(ticket));

    TicketActionRequest req = new TicketActionRequest(1L, "   ");

    assertThatThrownBy(() -> ticketService.resolve(50L, req, "agent1"))
        .isInstanceOf(BusinessRuleException.class);
  }

  @Test
  void getById_shouldThrowAccessDeniedForUnrelatedUser() {
    User stranger = User.builder().id(99L).username("stranger").isActive(true).build();
    Ticket ticket = Ticket.builder()
        .id(50L).requester(requester).supportTeam(itTeam).status(TicketStatus.OPEN).build();

    when(userRepository.findByUsername("stranger")).thenReturn(Optional.of(stranger));
    when(ticketRepository.findById(50L)).thenReturn(Optional.of(ticket));
    when(teamMemberRepository.existsBySupportTeamIdAndUserIdAndIsActiveTrue(10L, 99L)).thenReturn(false);

    assertThatThrownBy(() -> ticketService.getById(50L, "stranger"))
        .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
  }

  @Test
  void search_shouldThrowWhenSortByIsInvalid() {
    when(userRepository.findByUsername("budi")).thenReturn(Optional.of(requester));
    when(teamMemberRepository.findByUserIdAndIsActiveTrue(1L)).thenReturn(java.util.List.of());

    var criteria = new koda.helpdesk.ticket.dto.TicketFilterCriteria(
        null, null, null, null, null, null, null, null, null, "invalidField", "desc");

    assertThatThrownBy(() -> ticketService.search(criteria, 1, 10, "budi"))
        .isInstanceOf(BusinessRuleException.class);
  }
}