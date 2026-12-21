package koda.helpdesk.ticket.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import koda.helpdesk.ticket.dto.TicketHistoryResponse;
import koda.helpdesk.ticket.service.TicketHistoryService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tickets/{ticketId}/histories")
@RequiredArgsConstructor
public class TicketHistoryController {

  private final TicketHistoryService historyService;

  @GetMapping
  public ResponseEntity<List<TicketHistoryResponse>> getHistories(
      @PathVariable Long ticketId,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(historyService.getHistories(ticketId, jwt.getSubject()));
  }
}