package koda.helpdesk.ticket.dto;

import jakarta.validation.constraints.NotNull;

public record AssignTicketRequest(
        @NotNull(message = "Assigned ID is required") Long assigneeId,
        @NotNull(message = "Ticket version is required for concurrency control") Long version) {

}
