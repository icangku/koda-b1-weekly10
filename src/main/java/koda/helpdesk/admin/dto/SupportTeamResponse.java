package koda.helpdesk.admin.dto;

import koda.helpdesk.team.entity.SupportTeam;

public record SupportTeamResponse(
    Long id,
    String code,
    String name,
    String description,
    Boolean isActive) {
  public static SupportTeamResponse from(SupportTeam team) {
    return new SupportTeamResponse(
        team.getId(),
        team.getCode(),
        team.getName(),
        team.getDescription(),
        team.getIsActive());
  }
}