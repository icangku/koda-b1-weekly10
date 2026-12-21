package koda.helpdesk.ticket.dto;

import jakarta.validation.constraints.NotNull;

public record TicketActionRequest(
    @NotNull(message = "Ticket version is required") Long version,
    String reason) {

}
