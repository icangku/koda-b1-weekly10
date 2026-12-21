package koda.helpdesk.ticket.service;

import java.util.List;

import koda.helpdesk.ticket.dto.AssignTicketRequest;
import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketActionRequest;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketPageResponse;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.dto.TicketStatusSummaryResponse;
import koda.helpdesk.ticket.dto.UpdateTicketRequest;

public interface TicketService {
  TicketResponse create(CreateTicketRequest request, String currentUsername);

  TicketPageResponse search(TicketFilterCriteria criteria, int page, int size, String currentUsername);

  List<TicketResponse> findFiltered(TicketFilterCriteria criteria, String currentUsername);

  TicketStatusSummaryResponse getStatusSummary(String currentUsername);

  TicketResponse getById(Long id, String currentUsername);

  TicketResponse update(Long id, UpdateTicketRequest request, String currentUsername);

  void delete(Long id, String currentUsername);

  TicketResponse assign(Long ticketId, AssignTicketRequest request, String currentUsername);

  TicketResponse startWorking(Long ticketId, TicketActionRequest request, String currentUsername);

  TicketResponse hold(Long ticketId, TicketActionRequest request, String currentUsername);

  TicketResponse continueWork(Long ticketId, TicketActionRequest request, String currentUsername);

  TicketResponse resolve(Long ticketId, TicketActionRequest request, String currentUsername);

  TicketResponse reopen(Long ticketId, TicketActionRequest request, String currentUsername);

  TicketResponse confirmResolution(Long ticketId, TicketActionRequest request, String currentUsername);

  TicketResponse cancel(Long ticketId, TicketActionRequest request, String currentUsername);
}