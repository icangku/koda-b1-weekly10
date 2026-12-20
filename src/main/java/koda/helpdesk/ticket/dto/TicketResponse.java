package koda.helpdesk.ticket.dto;

import java.time.OffsetDateTime;

import koda.helpdesk.ticket.entity.Ticket;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.model.TicketType;

public record TicketResponse(
    Long id,
    String ticketNumber,
    String title,
    String description,
    Long requesterId,
    String requesterName,
    String requesterEmail,
    Long categoryId,
    String categoryName,
    Long supportTeamId,
    String supportTeamName,
    Long assigneeId,
    String assigneeName,
    TicketType ticketType,
    TicketPriority priority,
    TicketStatus status,
    String pendingReason,
    String resolutionSummary,
    String cancellationReason,
    Long version,
    OffsetDateTime assignedAt,
    OffsetDateTime startedAt,
    OffsetDateTime resolvedAt,
    OffsetDateTime closedAt,
    OffsetDateTime cancelledAt,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {
  public static TicketResponse from(Ticket ticket) {
    return new TicketResponse(
        ticket.getId(),
        ticket.getTicketNumber(),
        ticket.getTitle(),
        ticket.getDescription(),
        ticket.getRequester() != null ? ticket.getRequester().getId() : null,
        ticket.getRequester() != null ? ticket.getRequester().getFullName() : null,
        ticket.getRequester() != null ? ticket.getRequester().getEmail() : null,
        ticket.getCategory() != null ? ticket.getCategory().getId() : null,
        ticket.getCategory() != null ? ticket.getCategory().getName() : null,
        ticket.getSupportTeam() != null ? ticket.getSupportTeam().getId() : null,
        ticket.getSupportTeam() != null ? ticket.getSupportTeam().getName() : null,
        ticket.getAssignee() != null ? ticket.getAssignee().getId() : null,
        ticket.getAssignee() != null ? ticket.getAssignee().getFullName() : null,
        ticket.getTicketType(),
        ticket.getPriority(),
        ticket.getStatus(),
        ticket.getPendingReason(),
        ticket.getResolutionSummary(),
        ticket.getCancellationReason(),
        ticket.getVersion(),
        ticket.getAssignedAt(),
        ticket.getStartedAt(),
        ticket.getResolvedAt(),
        ticket.getClosedAt(),
        ticket.getCancelledAt(),
        ticket.getCreatedAt(),
        ticket.getUpdatedAt());
  }
}