package koda.helpdesk.ticket.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import koda.helpdesk.category.entity.Category;
import koda.helpdesk.category.repository.CategoryRepository;
import koda.helpdesk.config.TicketProperties;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.team.model.TeamMemberRole;
import koda.helpdesk.team.repository.SupportTeamMemberRepository;
import koda.helpdesk.ticket.dto.AssignTicketRequest;
import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketActionRequest;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketPageResponse;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.dto.TicketStatusSummaryResponse;
import koda.helpdesk.ticket.dto.UpdateTicketRequest;
import koda.helpdesk.ticket.entity.Ticket;
import koda.helpdesk.ticket.entity.TicketHistory;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.repository.TicketHistoryRepository;
import koda.helpdesk.ticket.repository.TicketRepository;
import koda.helpdesk.ticket.repository.TicketSpecifications;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

  private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
  private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
      "createdAt", "updatedAt", "title", "ticketNumber", "priority", "status", "ticketType",
      "assignedAt", "startedAt", "resolvedAt", "closedAt");

  private final TicketRepository ticketRepository;
  private final CategoryRepository categoryRepository;
  private final UserRepository userRepository;
  private final SupportTeamMemberRepository teamMemberRepository;
  private final TicketHistoryRepository ticketHistoryRepository;
  private final TicketProperties ticketProperties;

  @Override
  @Transactional
  public TicketResponse create(CreateTicketRequest request, String currentUsername) {
    User requester = findActiveUser(currentUsername);

    Category category = categoryRepository.findById(request.categoryId())
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

    if (!Boolean.TRUE.equals(category.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_CATEGORY", "Cannot create ticket with an inactive category");
    }
    if (!Boolean.TRUE.equals(category.getSupportTeam().getIsActive())) {
      throw new BusinessRuleException("INACTIVE_SUPPORT_TEAM", "Support team for this category is inactive");
    }

    Ticket ticket = Ticket.builder()
        .ticketNumber(generateTicketNumber())
        .requester(requester)
        .category(category)
        .supportTeam(category.getSupportTeam()) // Automatic Ticket Routing
        .title(request.title().trim())
        .description(request.description().trim())
        .ticketType(request.ticketType())
        .priority(request.priority())
        .status(TicketStatus.OPEN)
        .build();

    Ticket saved = ticketRepository.save(ticket);
    recordHistory(saved, requester, "CREATED", null,
        Map.of("status", saved.getStatus().name(), "supportTeam", saved.getSupportTeam().getCode()),
        "Ticket created and routed to " + saved.getSupportTeam().getName());

    return TicketResponse.from(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public TicketPageResponse search(TicketFilterCriteria criteria, int page, int size, String currentUsername) {
    User currentUser = findActiveUser(currentUsername);
    boolean isAdmin = hasRole(currentUser, "ADMIN");
    List<Long> memberTeamIds = getActiveTeamIds(currentUser.getId());

    int safePage = Math.max(page, 1);
    int defaultSize = ticketProperties.defaultPageSize() > 0 ? ticketProperties.defaultPageSize() : 10;
    int maxSize = ticketProperties.maxPageSize() > 0 ? ticketProperties.maxPageSize() : 50;
    int safeSize = size <= 0 ? defaultSize : Math.min(size, maxSize);

    Pageable pageable = PageRequest.of(safePage - 1, safeSize, resolveSort(criteria));
    Specification<Ticket> spec = TicketSpecifications.withFilterAndScope(criteria, currentUser, isAdmin, memberTeamIds);

    Page<Ticket> ticketPage = ticketRepository.findAll(spec, pageable);
    List<TicketResponse> items = ticketPage.getContent().stream()
        .map(TicketResponse::from)
        .toList();

    return new TicketPageResponse(
        items,
        safePage,
        safeSize,
        ticketPage.getTotalElements(),
        ticketPage.getTotalPages());
  }

  @Override
  @Transactional(readOnly = true)
  public List<TicketResponse> findFiltered(TicketFilterCriteria criteria, String currentUsername) {
    User currentUser = findActiveUser(currentUsername);
    boolean isAdmin = hasRole(currentUser, "ADMIN");
    List<Long> memberTeamIds = getActiveTeamIds(currentUser.getId());

    Specification<Ticket> spec = TicketSpecifications.withFilterAndScope(criteria, currentUser, isAdmin, memberTeamIds);
    return ticketRepository.findAll(spec, resolveSort(criteria)).stream()
        .map(TicketResponse::from)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public TicketStatusSummaryResponse getStatusSummary(String currentUsername) {
    User currentUser = findActiveUser(currentUsername);
    boolean isAdmin = hasRole(currentUser, "ADMIN");
    List<Long> memberTeamIds = getActiveTeamIds(currentUser.getId());

    Specification<Ticket> scopeSpec = TicketSpecifications.withFilterAndScope(null, currentUser, isAdmin,
        memberTeamIds);
    List<Ticket> visibleTickets = ticketRepository.findAll(scopeSpec);

    Map<String, Long> byStatus = visibleTickets.stream()
        .collect(java.util.stream.Collectors.groupingBy(
            t -> t.getStatus().name(),
            java.util.stream.Collectors.counting()));

    return new TicketStatusSummaryResponse(visibleTickets.size(), byStatus);
  }

  @Override
  @Transactional(readOnly = true)
  public TicketResponse getById(Long id, String currentUsername) {
    User viewer = findActiveUser(currentUsername);
    Ticket ticket = findTicket(id);
    verifyTicketReadAccess(ticket, viewer);
    return TicketResponse.from(ticket);
  }

  @Override
  @Transactional
  public TicketResponse update(Long id, UpdateTicketRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(id);
    verifyTicketModifyAccess(ticket, actor);

    if (ticket.getStatus() == TicketStatus.CLOSED || ticket.getStatus() == TicketStatus.CANCELLED) {
      throw new BusinessRuleException("TICKET_NOT_EDITABLE",
          "Closed or cancelled ticket cannot be modified");
    }

    Category category = categoryRepository.findById(request.categoryId())
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

    if (!Boolean.TRUE.equals(category.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_CATEGORY", "Cannot assign ticket to an inactive category");
    }
    if (!Boolean.TRUE.equals(category.getSupportTeam().getIsActive())) {
      throw new BusinessRuleException("INACTIVE_SUPPORT_TEAM", "Support team for this category is inactive");
    }

    ticket.setTitle(request.title().trim());
    ticket.setDescription(request.description().trim());
    ticket.setCategory(category);
    ticket.setSupportTeam(category.getSupportTeam());
    ticket.setPriority(request.priority());

    Ticket saved = ticketRepository.saveAndFlush(ticket);
    recordHistory(saved, actor, "UPDATED", null,
        Map.of("categoryId", category.getId(), "priority", saved.getPriority().name()),
        "Ticket details updated");
    return TicketResponse.from(saved);
  }

  @Override
  @Transactional
  public void delete(Long id, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(id);
    boolean isAdmin = hasRole(actor, "ADMIN");
    boolean isRequester = ticket.getRequester().getId().equals(actor.getId());
    if (!isAdmin && !(isRequester && ticket.getStatus() == TicketStatus.OPEN)) {
      throw new AccessDeniedException("You do not have permission to delete this ticket");
    }
    ticketRepository.delete(ticket);
  }

  @Override
  @Transactional
  public TicketResponse assign(Long ticketId, AssignTicketRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());

    if (ticket.getStatus() != TicketStatus.OPEN) {
      throw new BusinessRuleException("INVALID_STATUS", "Only OPEN tickets can be assigned or reassigned");
    }

    boolean isTeamSupervisor = teamMemberRepository.existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
        ticket.getSupportTeam().getId(), actor.getId(), TeamMemberRole.SUPERVISOR);
    if (!isTeamSupervisor) {
      throw new AccessDeniedException(
          "Only an active supervisor of team " + ticket.getSupportTeam().getName() + " can assign this ticket");
    }

    User assignee = userRepository.findById(request.assigneeId())
        .orElseThrow(() -> new ResourceNotFoundException("Assignee not found with id: " + request.assigneeId()));
    if (!Boolean.TRUE.equals(assignee.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_USER", "Cannot assign ticket to an inactive user");
    }

    boolean isActiveTeamMember = teamMemberRepository.existsBySupportTeamIdAndUserIdAndIsActiveTrue(
        ticket.getSupportTeam().getId(), assignee.getId());
    if (!isActiveTeamMember) {
      throw new BusinessRuleException("INVALID_ASSIGNEE",
          "Assignee must be an active member of " + ticket.getSupportTeam().getName());
    }

    Long oldAssigneeId = ticket.getAssignee() != null ? ticket.getAssignee().getId() : null;
    ticket.setAssignee(assignee);
    ticket.setAssignedAt(OffsetDateTime.now());
    // Status tetap OPEN saat assignment

    Ticket saved = ticketRepository.saveAndFlush(ticket);
    recordHistory(saved, actor, oldAssigneeId == null ? "ASSIGNED" : "REASSIGNED",
        oldAssigneeId != null ? Map.of("assigneeId", oldAssigneeId) : null,
        Map.of("assigneeId", assignee.getId(), "assigneeName", assignee.getFullName()),
        "Ticket assigned to " + assignee.getFullName());

    return TicketResponse.from(saved);
  }

  @Override
  @Transactional
  public TicketResponse startWorking(Long ticketId, TicketActionRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());
    verifyAssignedAgent(ticket, actor);

    if (ticket.getStatus() != TicketStatus.OPEN) {
      throw new BusinessRuleException("INVALID_TRANSITION", "Can only start working from OPEN status");
    }

    ticket.setStatus(TicketStatus.IN_PROGRESS);
    ticket.setStartedAt(OffsetDateTime.now());

    recordHistory(ticket, actor, "STARTED", Map.of("status", "OPEN"), Map.of("status", "IN_PROGRESS"),
        "Agent started working on ticket");
    return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
  }

  @Override
  @Transactional
  public TicketResponse hold(Long ticketId, TicketActionRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());
    verifyAssignedAgent(ticket, actor);

    if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
      throw new BusinessRuleException("INVALID_TRANSITION", "Can only hold ticket from IN_PROGRESS status");
    }
    if (!StringUtils.hasText(request.reason())) {
      throw new BusinessRuleException("REASON_REQUIRED", "Pending reason is required when holding a ticket");
    }

    ticket.setStatus(TicketStatus.PENDING);
    ticket.setPendingReason(request.reason().trim());

    recordHistory(ticket, actor, "HELD", Map.of("status", "IN_PROGRESS"),
        Map.of("status", "PENDING", "pendingReason", ticket.getPendingReason()),
        "Ticket put on hold: " + ticket.getPendingReason());
    return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
  }

  @Override
  @Transactional
  public TicketResponse continueWork(Long ticketId, TicketActionRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());
    verifyAssignedAgent(ticket, actor);

    if (ticket.getStatus() != TicketStatus.PENDING) {
      throw new BusinessRuleException("INVALID_TRANSITION", "Can only continue ticket from PENDING status");
    }

    ticket.setStatus(TicketStatus.IN_PROGRESS);

    recordHistory(ticket, actor, "CONTINUED", Map.of("status", "PENDING"), Map.of("status", "IN_PROGRESS"),
        "Agent resumed work on ticket");
    return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
  }

  @Override
  @Transactional
  public TicketResponse resolve(Long ticketId, TicketActionRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());
    verifyAssignedAgent(ticket, actor);

    if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
      throw new BusinessRuleException("INVALID_TRANSITION", "Can only resolve ticket from IN_PROGRESS status");
    }
    if (!StringUtils.hasText(request.reason())) {
      throw new BusinessRuleException("RESOLUTION_REQUIRED", "Resolution summary is required when resolving a ticket");
    }

    ticket.setStatus(TicketStatus.RESOLVED);
    ticket.setResolutionSummary(request.reason().trim());
    ticket.setResolvedAt(OffsetDateTime.now());

    recordHistory(ticket, actor, "RESOLVED", Map.of("status", "IN_PROGRESS"),
        Map.of("status", "RESOLVED", "resolutionSummary", ticket.getResolutionSummary()),
        "Ticket resolved: " + ticket.getResolutionSummary());
    return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
  }

  @Override
  @Transactional
  public TicketResponse reopen(Long ticketId, TicketActionRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());
    verifyRequester(ticket, actor);

    if (ticket.getStatus() != TicketStatus.RESOLVED) {
      throw new BusinessRuleException("INVALID_TRANSITION", "Can only reopen ticket from RESOLVED status");
    }

    ticket.setStatus(TicketStatus.IN_PROGRESS);
    recordHistory(ticket, actor, "REOPENED", Map.of("status", "RESOLVED"), Map.of("status", "IN_PROGRESS"),
        "Requester reopened the ticket");
    return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
  }

  @Override
  @Transactional
  public TicketResponse confirmResolution(Long ticketId, TicketActionRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());
    verifyRequester(ticket, actor);

    if (ticket.getStatus() != TicketStatus.RESOLVED) {
      throw new BusinessRuleException("INVALID_TRANSITION", "Can only confirm resolution from RESOLVED status");
    }

    ticket.setStatus(TicketStatus.CLOSED);
    ticket.setClosedAt(OffsetDateTime.now());

    recordHistory(ticket, actor, "CLOSED", Map.of("status", "RESOLVED"), Map.of("status", "CLOSED"),
        "Requester confirmed resolution and closed ticket");
    return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
  }

  @Override
  @Transactional
  public TicketResponse cancel(Long ticketId, TicketActionRequest request, String currentUsername) {
    User actor = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyVersion(ticket, request.version());

    boolean isRequester = ticket.getRequester().getId().equals(actor.getId());
    boolean isTeamSupervisor = teamMemberRepository.existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
        ticket.getSupportTeam().getId(), actor.getId(), TeamMemberRole.SUPERVISOR);

    if (ticket.getStatus() == TicketStatus.OPEN) {
      if (!isRequester && !isTeamSupervisor) {
        throw new AccessDeniedException("Only requester or team supervisor can cancel an OPEN ticket");
      }
    } else if (ticket.getStatus() == TicketStatus.IN_PROGRESS) {
      if (!isTeamSupervisor) {
        throw new AccessDeniedException("Only team supervisor can cancel an IN_PROGRESS ticket");
      }
    } else {
      throw new BusinessRuleException("INVALID_TRANSITION",
          "Ticket cannot be cancelled from status: " + ticket.getStatus());
    }

    String oldStatus = ticket.getStatus().name();
    ticket.setStatus(TicketStatus.CANCELLED);
    ticket.setCancellationReason(StringUtils.hasText(request.reason()) ? request.reason().trim() : null);
    ticket.setCancelledAt(OffsetDateTime.now());

    recordHistory(ticket, actor, "CANCELLED", Map.of("status", oldStatus),
        Map.of("status", "CANCELLED"), "Ticket cancelled");
    return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
  }

  // --- Helpers ---
  private User findActiveUser(String username) {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    if (!Boolean.TRUE.equals(user.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_USER", "User account is inactive");
    }
    return user;
  }

  private Ticket findTicket(Long id) {
    return ticketRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
  }

  private void verifyVersion(Ticket ticket, Long expectedVersion) {
    if (!ticket.getVersion().equals(expectedVersion)) {
      throw new ObjectOptimisticLockingFailureException(Ticket.class, ticket.getId());
    }
  }

  private void verifyAssignedAgent(Ticket ticket, User actor) {
    if (ticket.getAssignee() == null || !ticket.getAssignee().getId().equals(actor.getId())) {
      throw new AccessDeniedException("Only the assigned agent can perform this action");
    }
  }

  private void verifyRequester(Ticket ticket, User actor) {
    if (!ticket.getRequester().getId().equals(actor.getId())) {
      throw new AccessDeniedException("Only the ticket requester can perform this action");
    }
  }

  private void verifyTicketReadAccess(Ticket ticket, User user) {
    boolean isAdmin = hasRole(user, "ADMIN");
    boolean isRequester = ticket.getRequester().getId().equals(user.getId());
    boolean isTeamMember = teamMemberRepository.existsBySupportTeamIdAndUserIdAndIsActiveTrue(
        ticket.getSupportTeam().getId(), user.getId());
    if (!isAdmin && !isRequester && !isTeamMember) {
      throw new AccessDeniedException("You do not have permission to view this ticket");
    }
  }

  private void verifyTicketModifyAccess(Ticket ticket, User actor) {
    boolean isAdmin = hasRole(actor, "ADMIN");
    boolean isRequester = ticket.getRequester().getId().equals(actor.getId());
    boolean isTeamSupervisor = teamMemberRepository.existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
        ticket.getSupportTeam().getId(), actor.getId(), TeamMemberRole.SUPERVISOR);
    if (!isAdmin && !isRequester && !isTeamSupervisor) {
      throw new AccessDeniedException("You do not have permission to modify this ticket");
    }
  }

  private void recordHistory(Ticket ticket, User actor, String action,
      Map<String, Object> oldValues, Map<String, Object> newValues, String description) {
    TicketHistory history = TicketHistory.builder()
        .ticket(ticket)
        .actor(actor)
        .action(action)
        .oldValues(oldValues)
        .newValues(newValues)
        .description(description)
        .build();
    ticketHistoryRepository.save(history);
  }

  private String generateTicketNumber() {
    String prefix = StringUtils.hasText(ticketProperties.codePrefix()) ? ticketProperties.codePrefix().trim() : "TKT";
    String datePart = LocalDate.now(ZoneOffset.UTC).format(DATE_FMT);
    String randomSuffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    return String.format("%s-%s-%s", prefix, datePart, randomSuffix);
  }

  private Sort resolveSort(TicketFilterCriteria criteria) {
    String sortBy = criteria != null && StringUtils.hasText(criteria.sortBy()) ? criteria.sortBy().trim() : "createdAt";
    if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
      throw new BusinessRuleException("INVALID_SORT_FIELD", "Unsupported sortBy field: " + sortBy);
    }
    Sort.Direction direction = criteria != null && "asc".equalsIgnoreCase(criteria.sortDir())
        ? Sort.Direction.ASC
        : Sort.Direction.DESC;
    return Sort.by(direction, sortBy);
  }

  private boolean hasRole(User user, String roleCode) {
    return user.getUserRoles().stream()
        .anyMatch(ur -> roleCode.equals(ur.getRole().getCode()));
  }

  private List<Long> getActiveTeamIds(Long userId) {
    return teamMemberRepository.findByUserIdAndIsActiveTrue(userId).stream()
        .map(member -> member.getSupportTeam().getId())
        .toList();
  }
}