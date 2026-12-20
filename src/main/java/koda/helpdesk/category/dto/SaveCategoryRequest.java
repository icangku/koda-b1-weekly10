package koda.helpdesk.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SaveCategoryRequest(
        @NotNull(message = "Support team ID is required") Long supportTeamId,

        @NotBlank(message = "Category code is required") @Size(max = 30, message = "Category code must not exceed 30 characters") String code,

        @NotBlank(message = "Category name is required") @Size(max = 100, message = "Category name must not exceed 100 characters") String name,

        String description,
        Boolean isActive) {
}