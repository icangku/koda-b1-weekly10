package koda.helpdesk.ticket.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.team.repository.SupportTeamMemberRepository;
import koda.helpdesk.ticket.dto.CreateCommentRequest;
import koda.helpdesk.ticket.dto.TicketCommentResponse;
import koda.helpdesk.ticket.entity.Ticket;
import koda.helpdesk.ticket.entity.TicketComment;
import koda.helpdesk.ticket.repository.TicketCommentRepository;
import koda.helpdesk.ticket.repository.TicketRepository;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketCommentService {

  private final TicketRepository ticketRepository;
  private final TicketCommentRepository commentRepository;
  private final UserRepository userRepository;
  private final SupportTeamMemberRepository teamMemberRepository;

  @Transactional
  public TicketCommentResponse addComment(Long ticketId, CreateCommentRequest request, String currentUsername) {
    User author = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);

    boolean isRequester = ticket.getRequester().getId().equals(author.getId());
    boolean isTeamMember = isActiveTeamMember(ticket, author);
    boolean isAdmin = hasRole(author, "ADMIN");

    if (!isRequester && !isTeamMember && !isAdmin) {
      throw new AccessDeniedException("You do not have permission to comment on this ticket");
    }

    boolean isInternal = Boolean.TRUE.equals(request.isInternal());
    if (isInternal && !isTeamMember && !isAdmin) {
      throw new AccessDeniedException("Only support team members or admins can create internal notes");
    }

    TicketComment comment = TicketComment.builder()
        .ticket(ticket)
        .author(author)
        .content(request.content().trim())
        .isInternal(isInternal)
        .build();

    return TicketCommentResponse.from(commentRepository.save(comment));
  }

  @Transactional(readOnly = true)
  public List<TicketCommentResponse> getComments(Long ticketId, String currentUsername) {
    User viewer = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);

    boolean isRequester = ticket.getRequester().getId().equals(viewer.getId());
    boolean isTeamMember = isActiveTeamMember(ticket, viewer);
    boolean isAdmin = hasRole(viewer, "ADMIN");

    if (!isRequester && !isTeamMember && !isAdmin) {
      throw new AccessDeniedException("You do not have permission to view comments on this ticket");
    }

    boolean canSeeInternal = isTeamMember || isAdmin;

    return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
        .filter(comment -> canSeeInternal || !Boolean.TRUE.equals(comment.getIsInternal()))
        .map(TicketCommentResponse::from)
        .toList();
  }

  private User findActiveUser(String username) {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    if (!Boolean.TRUE.equals(user.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_USER", "User account is inactive");
    }
    return user;
  }

  private Ticket findTicket(Long ticketId) {
    return ticketRepository.findById(ticketId)
        .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
  }

  private boolean isActiveTeamMember(Ticket ticket, User user) {
    return teamMemberRepository.existsBySupportTeamIdAndUserIdAndIsActiveTrue(
        ticket.getSupportTeam().getId(), user.getId());
  }

  private boolean hasRole(User user, String roleCode) {
    return user.getUserRoles().stream()
        .anyMatch(ur -> roleCode.equals(ur.getRole().getCode()));
  }
}