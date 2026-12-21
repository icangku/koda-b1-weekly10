package koda.helpdesk.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignRoleRequest(
    @NotBlank(message = "Role code is required") String roleCode) {
}