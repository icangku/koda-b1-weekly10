package koda.helpdesk.auth.dto;

import java.util.List;

import koda.helpdesk.user.entity.User;

public record CurrentUserResponse(
    Long id,
    String username,
    String employeeName,
    String fullName,
    String email,
    String phone,
    Boolean isActive,
    List<String> roles) {
  public static CurrentUserResponse from(User user, List<String> roles) {
    return new CurrentUserResponse(user.getId(), user.getUsername(), user.getEmployeeNumber(), user.getFullName(),
        user.getEmail(), user.getPhone(), user.getIsActive(), roles);
  }
}
