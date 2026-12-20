package koda.helpdesk.ticket.service;

import java.util.List;

import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketPageResponse;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.dto.UpdateTicketRequest;

public interface TicketService {
  TicketResponse create(CreateTicketRequest request);

  TicketPageResponse search(TicketFilterCriteria criteria, int page, int size);

  List<TicketResponse> findFiltered(TicketFilterCriteria criteria);

  TicketResponse getById(Long id);

  TicketResponse update(Long id, UpdateTicketRequest request);

  void delete(Long id);
}