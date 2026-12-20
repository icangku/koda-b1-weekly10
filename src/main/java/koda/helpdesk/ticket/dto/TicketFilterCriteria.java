package koda.helpdesk.ticket.dto;

import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;

public record TicketFilterCriteria(
    String search,
    Long categoryId,
    TicketPriority priority,
    TicketStatus status,
    String sortBy,
    String sortDir) {
}