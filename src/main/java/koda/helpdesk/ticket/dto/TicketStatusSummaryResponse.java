package koda.helpdesk.ticket.dto;

import java.util.Map;

public record TicketStatusSummaryResponse(
    long total,
    Map<String, Long> byStatus) {
}