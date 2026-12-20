package koda.helpdesk.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import koda.helpdesk.user.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByCode(String code);
}