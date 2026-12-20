package koda.helpdesk.ticket.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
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
import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketPageResponse;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.dto.UpdateTicketRequest;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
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
  public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request) {
    TicketResponse created = ticketService.create(request);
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
      @RequestParam(required = false) TicketPriority priority,
      @RequestParam(required = false) TicketStatus status,
      @RequestParam(defaultValue = "createdAt") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDir,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    TicketFilterCriteria criteria = new TicketFilterCriteria(search, categoryId, priority, status, sortBy, sortDir);
    return ResponseEntity.ok(ticketService.search(criteria, page, size));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get ticket detail by ID")
  public ResponseEntity<TicketResponse> getById(@PathVariable Long id) {
    return ResponseEntity.ok(ticketService.getById(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update an existing ticket")
  public ResponseEntity<TicketResponse> update(
      @PathVariable Long id,
      @Valid @RequestBody UpdateTicketRequest request) {
    return ResponseEntity.ok(ticketService.update(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a ticket")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    ticketService.delete(id);
    return ResponseEntity.noContent().build();
  }
}