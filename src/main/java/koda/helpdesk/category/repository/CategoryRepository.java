package koda.helpdesk.category.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import koda.helpdesk.category.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
  @Override
  @EntityGraph(attributePaths = { "supportTeam" })
  List<Category> findAll();

  @Override
  @EntityGraph(attributePaths = { "supportTeam" })
  Optional<Category> findById(Long id);

  boolean existsByCode(String code);

  boolean existsByCodeAndIdNot(String code, Long id);
}