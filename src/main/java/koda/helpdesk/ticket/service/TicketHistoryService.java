package koda.helpdesk.ticket.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.team.repository.SupportTeamMemberRepository;
import koda.helpdesk.ticket.dto.TicketHistoryResponse;
import koda.helpdesk.ticket.entity.Ticket;
import koda.helpdesk.ticket.repository.TicketHistoryRepository;
import koda.helpdesk.ticket.repository.TicketRepository;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {

  private final TicketRepository ticketRepository;
  private final TicketHistoryRepository historyRepository;
  private final UserRepository userRepository;
  private final SupportTeamMemberRepository teamMemberRepository;

  @Transactional(readOnly = true)
  public List<TicketHistoryResponse> getHistories(Long ticketId, String currentUsername) {
    User viewer = userRepository.findByUsername(currentUsername)
        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + currentUsername));
    if (!Boolean.TRUE.equals(viewer.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_USER", "User account is inactive");
    }
    Ticket ticket = ticketRepository.findById(ticketId)
        .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

    boolean isRequester = ticket.getRequester().getId().equals(viewer.getId());
    boolean isTeamMember = teamMemberRepository.existsBySupportTeamIdAndUserIdAndIsActiveTrue(
        ticket.getSupportTeam().getId(), viewer.getId());
    boolean isAdmin = viewer.getUserRoles().stream()
        .anyMatch(ur -> "ADMIN".equals(ur.getRole().getCode()));

    if (!isRequester && !isTeamMember && !isAdmin) {
      throw new AccessDeniedException("You do not have permission to view history for this ticket");
    }

    return historyRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
        .map(TicketHistoryResponse::from)
        .toList();
  }
}