package koda.helpdesk.report.service;

import java.io.OutputStream;

import koda.helpdesk.ticket.dto.TicketFilterCriteria;

public interface TicketReportService {
  void writeCsv(TicketFilterCriteria criteria, OutputStream outputStream, String currentUsername);
}