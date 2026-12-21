package koda.helpdesk.ticket.dto;

import java.time.OffsetDateTime;
import java.util.Map;

import koda.helpdesk.ticket.entity.TicketHistory;

public record TicketHistoryResponse(
    Long id,
    Long ticketId,
    Long actorId,
    String actorName,
    String action,
    Map<String, Object> oldValues,
    Map<String, Object> newValues,
    String description,
    OffsetDateTime createdAt) {
  public static TicketHistoryResponse from(TicketHistory history) {
    return new TicketHistoryResponse(
        history.getId(),
        history.getTicket() != null ? history.getTicket().getId() : null,
        history.getActor() != null ? history.getActor().getId() : null,
        history.getActor() != null ? history.getActor().getFullName() : null,
        history.getAction(),
        history.getOldValues(),
        history.getNewValues(),
        history.getDescription(),
        history.getCreatedAt());
  }
}