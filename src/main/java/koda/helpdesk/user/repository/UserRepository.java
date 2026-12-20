package koda.helpdesk.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import koda.helpdesk.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
  @EntityGraph(attributePaths = { "userRoles", "userRoles.role" })
  Optional<User> findByUsername(String username);

  Optional<User> findByEmail(String email);

  boolean existsByUsername(String username);

  boolean existsByEmail(String email);

  boolean existsByEmployeeNumber(String employeeNumber);
}