package koda.helpdesk.ticket.dto;

import java.time.OffsetDateTime;

import koda.helpdesk.ticket.entity.TicketComment;

public record TicketCommentResponse(
    Long id,
    Long ticketId,
    Long authorId,
    String authorName,
    String content,
    Boolean isInternal,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {

  public static TicketCommentResponse from(TicketComment comment) {
    return new TicketCommentResponse(
        comment.getId(),
        comment.getTicket() != null ? comment.getTicket().getId() : null,
        comment.getAuthor() != null ? comment.getAuthor().getId() : null,
        comment.getAuthor() != null ? comment.getAuthor().getFullName() : null,
        comment.getContent(),
        comment.getIsInternal(),
        comment.getCreatedAt(),
        comment.getUpdatedAt());
  }
}
