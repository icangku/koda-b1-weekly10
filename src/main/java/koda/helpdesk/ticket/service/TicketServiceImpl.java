package koda.helpdesk.ticket.service;

import java.util.List;

import org.springframework.stereotype.Service;

import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketPageResponse;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.dto.UpdateTicketRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

  @Override
  public TicketResponse create(CreateTicketRequest request) {
    throw new UnsupportedOperationException("Ticket JPA & Auth migration in progress");
  }

  @Override
  public TicketPageResponse search(TicketFilterCriteria criteria, int page, int size) {
    return new TicketPageResponse(List.of(), Math.max(page, 1), size <= 0 ? 10 : size, 0, 0);
  }

  @Override
  public List<TicketResponse> findFiltered(TicketFilterCriteria criteria) {
    return List.of();
  }

  @Override
  public TicketResponse getById(Long id) {
    throw new UnsupportedOperationException("Ticket JPA & Auth migration in progress");
  }

  @Override
  public TicketResponse update(Long id, UpdateTicketRequest request) {
    throw new UnsupportedOperationException("Ticket JPA & Auth migration in progress");
  }

  @Override
  public void delete(Long id) {
    throw new UnsupportedOperationException("Ticket JPA & Auth migration in progress");
  }
}