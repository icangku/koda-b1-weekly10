package koda.helpdesk.ticket.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import koda.helpdesk.ticket.dto.CreateCommentRequest;
import koda.helpdesk.ticket.dto.TicketCommentResponse;
import koda.helpdesk.ticket.service.TicketCommentService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor
public class TicketCommentController {

  private final TicketCommentService commentService;

  @PostMapping
  public ResponseEntity<TicketCommentResponse> addComment(
      @PathVariable Long ticketId,
      @Valid @RequestBody CreateCommentRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(commentService.addComment(ticketId, request, jwt.getSubject()));
  }

  @GetMapping
  public ResponseEntity<List<TicketCommentResponse>> getComments(
      @PathVariable Long ticketId,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(commentService.getComments(ticketId, jwt.getSubject()));
  }
}