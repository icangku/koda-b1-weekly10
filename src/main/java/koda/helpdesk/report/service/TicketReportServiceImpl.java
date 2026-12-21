package koda.helpdesk.report.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketReportServiceImpl implements TicketReportService {

  private final TicketService ticketService;

  @Override
  public void writeCsv(TicketFilterCriteria criteria, OutputStream outputStream, String currentUsername) {
    List<TicketResponse> tickets = ticketService.findFiltered(criteria, currentUsername);

    try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
      writer.write(
          "Ticket Number,Title,Category,Support Team,Type,Priority,Status,Requester Name,Requester Email,Assignee,Created At");
      writer.newLine();

      for (TicketResponse t : tickets) {
        writer.write(String.join(",",
            toSafeCsvCell(t.ticketNumber()),
            toSafeCsvCell(t.title()),
            toSafeCsvCell(t.categoryName()),
            toSafeCsvCell(t.supportTeamName()),
            toSafeCsvCell(t.ticketType() != null ? t.ticketType().name() : ""),
            toSafeCsvCell(t.priority() != null ? t.priority().name() : ""),
            toSafeCsvCell(t.status() != null ? t.status().name() : ""),
            toSafeCsvCell(t.requesterName()),
            toSafeCsvCell(t.requesterEmail()),
            toSafeCsvCell(t.assigneeName()),
            toSafeCsvCell(t.createdAt() != null ? t.createdAt().toString() : "")));
        writer.newLine();
      }

      writer.flush();
    } catch (IOException e) {
      throw new IllegalStateException("Failed to write CSV report", e);
    }
  }

  private String toSafeCsvCell(String value) {
    if (value == null) {
      return "\"\"";
    }
    String sanitized = value;
    if (!sanitized.isEmpty() && "=+-@\t\r".indexOf(sanitized.charAt(0)) >= 0) {
      sanitized = "'" + sanitized;
    }
    return "\"" + sanitized.replace("\"", "\"\"") + "\"";
  }
}