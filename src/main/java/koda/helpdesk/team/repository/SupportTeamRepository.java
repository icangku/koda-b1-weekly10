package koda.helpdesk.team.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import koda.helpdesk.team.entity.SupportTeam;

public interface SupportTeamRepository extends JpaRepository<SupportTeam, Long> {
  Optional<SupportTeam> findByCode(String code);

  boolean existsByCode(String code);
}