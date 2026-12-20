package koda.helpdesk.category.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import koda.helpdesk.category.dto.CategoryResponse;
import koda.helpdesk.category.dto.SaveCategoryRequest;
import koda.helpdesk.category.entity.Category;
import koda.helpdesk.category.repository.CategoryRepository;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.team.entity.SupportTeam;
import koda.helpdesk.team.repository.SupportTeamRepository;
import koda.helpdesk.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

  private final CategoryRepository categoryRepository;
  private final SupportTeamRepository supportTeamRepository;
  private final TicketRepository ticketRepository;

  @Override
  @Transactional
  public CategoryResponse create(SaveCategoryRequest request) {
    String normalizedCode = request.code().trim().toUpperCase();
    if (categoryRepository.existsByCode(normalizedCode)) {
      throw new BusinessRuleException("DUPLICATE_CATEGORY_CODE", "Category code already exists: " + normalizedCode);
    }

    SupportTeam team = supportTeamRepository.findById(request.supportTeamId())
        .orElseThrow(() -> new ResourceNotFoundException("Support team not found with id: " + request.supportTeamId()));

    if (!Boolean.TRUE.equals(team.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_SUPPORT_TEAM", "Cannot assign category to an inactive support team");
    }

    Category category = Category.builder()
        .supportTeam(team)
        .code(normalizedCode)
        .name(request.name().trim())
        .description(request.description() != null ? request.description().trim() : null)
        .isActive(request.isActive() == null || request.isActive())
        .build();

    Category saved = categoryRepository.save(category);
    log.info("Created category id={} code={} team={}", saved.getId(), saved.getCode(), team.getCode());
    return CategoryResponse.from(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public List<CategoryResponse> getAll() {
    return categoryRepository.findAll().stream()
        .map(CategoryResponse::from)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public CategoryResponse getById(Long id) {
    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    return CategoryResponse.from(category);
  }

  @Override
  @Transactional
  public CategoryResponse update(Long id, SaveCategoryRequest request) {
    Category existing = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

    String normalizedCode = request.code().trim().toUpperCase();
    if (categoryRepository.existsByCodeAndIdNot(normalizedCode, id)) {
      throw new BusinessRuleException("DUPLICATE_CATEGORY_CODE", "Category code already exists: " + normalizedCode);
    }

    SupportTeam team = supportTeamRepository.findById(request.supportTeamId())
        .orElseThrow(() -> new ResourceNotFoundException("Support team not found with id: " + request.supportTeamId()));

    if (!Boolean.TRUE.equals(team.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_SUPPORT_TEAM", "Cannot assign category to an inactive support team");
    }

    existing.setSupportTeam(team);
    existing.setCode(normalizedCode);
    existing.setName(request.name().trim());
    existing.setDescription(request.description() != null ? request.description().trim() : null);
    if (request.isActive() != null) {
      existing.setIsActive(request.isActive());
    }

    log.info("Updated category id={} code={}", existing.getId(), existing.getCode());
    return CategoryResponse.from(existing);
  }

  @Override
  @Transactional
  public void delete(Long id) {
    Category existing = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

    if (ticketRepository.existsByCategoryId(id)) {
      throw new BusinessRuleException("CATEGORY_IN_USE",
          "Cannot delete category that is referenced by existing tickets");
    }

    categoryRepository.delete(existing);
    log.info("Deleted category id={}", id);
  }
}