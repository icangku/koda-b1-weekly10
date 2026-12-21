package koda.helpdesk.admin.dto;

import java.util.List;

import koda.helpdesk.user.entity.User;

public record AdminUserResponse(
    Long id,
    String username,
    String employeeNumber,
    String fullName,
    String email,
    String phone,
    Boolean isActive,
    List<String> roles) {
  public static AdminUserResponse from(User user) {
    List<String> roles = user.getUserRoles().stream()
        .map(ur -> ur.getRole().getCode())
        .toList();
    return new AdminUserResponse(
        user.getId(),
        user.getUsername(),
        user.getEmployeeNumber(),
        user.getFullName(),
        user.getEmail(),
        user.getPhone(),
        user.getIsActive(),
        roles);
  }
}