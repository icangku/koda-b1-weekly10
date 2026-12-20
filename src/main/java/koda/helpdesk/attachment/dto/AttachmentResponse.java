package koda.helpdesk.attachment.dto;

import java.time.OffsetDateTime;

import koda.helpdesk.ticket.entity.TicketAttachment;

public record AttachmentResponse(
    Long id,
    Long ticketId,
    Long commentId,
    Long uploadedById,
    String uploadedByName,
    String originalFilename,
    String contentType,
    String fileExtension,
    Long fileSize,
    String checksum,
    OffsetDateTime createdAt) {
  public static AttachmentResponse from(TicketAttachment attachment) {
    return new AttachmentResponse(
        attachment.getId(),
        attachment.getTicket() != null ? attachment.getTicket().getId() : null,
        attachment.getComment() != null ? attachment.getComment().getId() : null,
        attachment.getUploadedBy() != null ? attachment.getUploadedBy().getId() : null,
        attachment.getUploadedBy() != null ? attachment.getUploadedBy().getFullName() : null,
        attachment.getOriginalFilename(),
        attachment.getContentType(),
        attachment.getFileExtension(),
        attachment.getFileSize(),
        attachment.getChecksum(),
        attachment.getCreatedAt());
  }
}