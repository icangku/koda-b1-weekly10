package koda.helpdesk.ticket.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import koda.helpdesk.ticket.entity.TicketHistory;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
  @EntityGraph(attributePaths = { "actor" })
  List<TicketHistory> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}