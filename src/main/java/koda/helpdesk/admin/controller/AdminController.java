package koda.helpdesk.admin.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import koda.helpdesk.admin.dto.AddTeamMemberRequest;
import koda.helpdesk.admin.dto.AdminUserResponse;
import koda.helpdesk.admin.dto.AssignRoleRequest;
import koda.helpdesk.admin.dto.SupportTeamRequest;
import koda.helpdesk.admin.dto.SupportTeamResponse;
import koda.helpdesk.admin.service.AdminManagementService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

  private final AdminManagementService adminService;

  @GetMapping("/users")
  public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
    return ResponseEntity.ok(adminService.getAllUsers());
  }

  @PostMapping("/users/{userId}/roles")
  public ResponseEntity<AdminUserResponse> assignRole(
      @PathVariable Long userId,
      @Valid @RequestBody AssignRoleRequest request) {
    return ResponseEntity.ok(adminService.assignRole(userId, request.roleCode()));
  }

  @PatchMapping("/users/{userId}/status")
  public ResponseEntity<AdminUserResponse> setUserActive(
      @PathVariable Long userId,
      @RequestParam boolean active) {
    return ResponseEntity.ok(adminService.setUserActive(userId, active));
  }

  @GetMapping("/teams")
  public ResponseEntity<List<SupportTeamResponse>> getAllTeams() {
    return ResponseEntity.ok(adminService.getAllTeams());
  }

  @PostMapping("/teams")
  public ResponseEntity<SupportTeamResponse> createTeam(@Valid @RequestBody SupportTeamRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createTeam(request));
  }

  @PatchMapping("/teams/{teamId}/status")
  public ResponseEntity<SupportTeamResponse> setTeamActive(
      @PathVariable Long teamId,
      @RequestParam boolean active) {
    return ResponseEntity.ok(adminService.setTeamActive(teamId, active));
  }

  @PostMapping("/teams/{teamId}/members")
  public ResponseEntity<Void> addTeamMember(
      @PathVariable Long teamId,
      @Valid @RequestBody AddTeamMemberRequest request) {
    adminService.addTeamMember(teamId, request);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }
}