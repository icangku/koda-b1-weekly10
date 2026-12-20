package koda.helpdesk.team.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import koda.helpdesk.team.entity.SupportTeamMember;
import koda.helpdesk.team.model.TeamMemberRole;

public interface SupportTeamMemberRepository extends JpaRepository<SupportTeamMember, Long> {
  Optional<SupportTeamMember> findBySupportTeamIdAndUserId(Long supportTeamId, Long userId);

  boolean existsBySupportTeamIdAndUserIdAndIsActiveTrue(Long supportTeamId, Long userId);

  boolean existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
      Long supportTeamId, Long userId, TeamMemberRole memberRole);

  List<SupportTeamMember> findByUserIdAndIsActiveTrue(Long userId);
}