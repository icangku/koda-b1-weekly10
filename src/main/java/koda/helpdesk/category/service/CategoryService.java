package koda.helpdesk.category.service;

import java.util.List;

import koda.helpdesk.category.dto.CategoryResponse;
import koda.helpdesk.category.dto.SaveCategoryRequest;

public interface CategoryService {
  CategoryResponse create(SaveCategoryRequest request);

  List<CategoryResponse> getAll();

  CategoryResponse getById(Long id);

  CategoryResponse update(Long id, SaveCategoryRequest request);

  void delete(Long id);
}
