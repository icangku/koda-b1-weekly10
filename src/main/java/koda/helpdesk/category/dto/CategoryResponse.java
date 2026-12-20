package koda.helpdesk.category.dto;

import java.time.OffsetDateTime;

import koda.helpdesk.category.entity.Category;

public record CategoryResponse(
    Long id,
    Long supportTeamId,
    String supportTeamName,
    String code,
    String name,
    String description,
    Boolean isActive,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {
  public static CategoryResponse from(Category category) {
    return new CategoryResponse(
        category.getId(),
        category.getSupportTeam() != null ? category.getSupportTeam().getId() : null,
        category.getSupportTeam() != null ? category.getSupportTeam().getName() : null,
        category.getCode(),
        category.getName(),
        category.getDescription(),
        category.getIsActive(),
        category.getCreatedAt(),
        category.getUpdatedAt());
  }
}