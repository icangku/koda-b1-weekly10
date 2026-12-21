package koda.helpdesk.admin.dto;

import jakarta.validation.constraints.NotNull;
import koda.helpdesk.team.model.TeamMemberRole;

public record AddTeamMemberRequest(
    @NotNull(message = "User ID is required") Long userId,
    @NotNull(message = "Member role is required (AGENT or SUPERVISOR)") TeamMemberRole memberRole) {
}