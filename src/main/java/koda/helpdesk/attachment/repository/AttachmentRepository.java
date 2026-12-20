package koda.helpdesk.attachment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import koda.helpdesk.ticket.entity.TicketAttachment;

public interface AttachmentRepository extends JpaRepository<TicketAttachment, Long> {
  @EntityGraph(attributePaths = { "ticket", "comment", "uploadedBy" })
  List<TicketAttachment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

  @EntityGraph(attributePaths = { "ticket", "comment" })
  Optional<TicketAttachment> findByIdAndTicketId(Long id, Long ticketId);
}