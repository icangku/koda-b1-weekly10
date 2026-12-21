package koda.helpdesk.ticket.dto;

import java.time.OffsetDateTime;

import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.model.TicketType;

public record TicketFilterCriteria(
		String search,
		Long categoryId,
		Long supportTeamId,
		Long assigneeId,
		TicketType ticketType,
		TicketPriority priority,
		TicketStatus status,
		OffsetDateTime createdFrom,
		OffsetDateTime createdTo,
		String sortBy,
		String sortDir) {
}