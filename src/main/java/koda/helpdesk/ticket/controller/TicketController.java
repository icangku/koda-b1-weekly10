package koda.helpdesk.ticket.controller;

import java.net.URI;
import java.time.OffsetDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import koda.helpdesk.ticket.dto.AssignTicketRequest;
import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketActionRequest;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketPageResponse;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.dto.TicketStatusSummaryResponse;
import koda.helpdesk.ticket.dto.UpdateTicketRequest;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.model.TicketType;
import koda.helpdesk.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Helpdesk ticket CRUD, search, filter, sort, and pagination")
public class TicketController {

  private final TicketService ticketService;

  @PostMapping
  @Operation(summary = "Create a new ticket (initial status is OPEN)")
  public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request,
      @AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {
    TicketResponse created = ticketService.create(request, jwt.getSubject());
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(created.id())
        .toUri();
    return ResponseEntity.created(location).body(created);
  }

  @GetMapping
  @Operation(summary = "Search, filter, sort, and paginate tickets")
  public ResponseEntity<TicketPageResponse> getAll(
      @RequestParam(required = false) String search,
      @RequestParam(required = false) Long categoryId,
      @RequestParam(required = false) Long supportTeamId,
      @RequestParam(required = false) Long assigneeId,
      @RequestParam(required = false) TicketType ticketType,
      @RequestParam(required = false) TicketPriority priority,
      @RequestParam(required = false) TicketStatus status,
      @RequestParam(required = false) OffsetDateTime createdFrom,
      @RequestParam(required = false) OffsetDateTime createdTo,
      @RequestParam(defaultValue = "createdAt") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDir,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @AuthenticationPrincipal Jwt jwt) {
    TicketFilterCriteria criteria = new TicketFilterCriteria(
        search, categoryId, supportTeamId, assigneeId, ticketType,
        priority, status, createdFrom, createdTo, sortBy, sortDir);
    return ResponseEntity.ok(ticketService.search(criteria, page, size, jwt.getSubject()));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get ticket detail by ID")
  public ResponseEntity<TicketResponse> getById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.getById(id, jwt.getSubject()));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update an existing ticket")
  public ResponseEntity<TicketResponse> update(
      @PathVariable Long id,
      @Valid @RequestBody UpdateTicketRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.update(id, request, jwt.getSubject()));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a ticket")
  public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
    ticketService.delete(id, jwt.getSubject());
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/assign")
  @Operation(summary = "Assign or reassign an OPEN ticket (Supervisor only)")
  public ResponseEntity<TicketResponse> assign(@PathVariable Long id, @Valid @RequestBody AssignTicketRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.assign(id, request, jwt.getSubject()));
  }

  @PostMapping("/{id}/start")
  @Operation(summary = "Start working on an OPEN ticket (Assigned Agent Only)")
  public ResponseEntity<TicketResponse> startWorking(@PathVariable Long id,
      @Valid @RequestBody TicketActionRequest request, @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.startWorking(id, request, jwt.getSubject()));
  }

  @PostMapping("/{id}/hold")
  public ResponseEntity<TicketResponse> hold(@PathVariable Long id, @Valid @RequestBody TicketActionRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.hold(id, request, jwt.getSubject()));
  }

  @PostMapping("/{id}/continue")
  public ResponseEntity<TicketResponse> continueWork(@PathVariable Long id,
      @Valid @RequestBody TicketActionRequest request, @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.continueWork(id, request, jwt.getSubject()));
  }

  @PostMapping("/{id}/resolve")
  @Operation(summary = "Resolve an IN_PROGRESS ticket (Assigned Agent only)")
  public ResponseEntity<TicketResponse> resolve(
      @PathVariable Long id,
      @Valid @RequestBody TicketActionRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.resolve(id, request, jwt.getSubject()));
  }

  @PostMapping("/{id}/reopen")
  @Operation(summary = "Reopen a RESOLVED ticket (Requester only)")
  public ResponseEntity<TicketResponse> reopen(
      @PathVariable Long id,
      @Valid @RequestBody TicketActionRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.reopen(id, request, jwt.getSubject()));
  }

  @PostMapping("/{id}/confirm")
  @Operation(summary = "Confirm resolution and close a RESOLVED ticket (Requester only)")
  public ResponseEntity<TicketResponse> confirmResolution(
      @PathVariable Long id,
      @Valid @RequestBody TicketActionRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.confirmResolution(id, request, jwt.getSubject()));
  }

  @PostMapping("/{id}/cancel")
  @Operation(summary = "Cancel an OPEN or IN_PROGRESS ticket")
  public ResponseEntity<TicketResponse> cancel(
      @PathVariable Long id,
      @Valid @RequestBody TicketActionRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.cancel(id, request, jwt.getSubject()));
  }

  @GetMapping("/summary")
  public ResponseEntity<TicketStatusSummaryResponse> getSummary(@AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(ticketService.getStatusSummary(jwt.getSubject()));
  }
}