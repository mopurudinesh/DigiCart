package com.digicart.catalog.category.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.catalog.category.dto.CategoryResponse;
import com.digicart.catalog.category.repository.CategoryRepository;

@Service
public class CategoryCatalogService {
    private final CategoryRepository categories;

    public CategoryCatalogService(CategoryRepository categories) {
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        List<com.digicart.catalog.category.entity.Category> active = categories.findByActiveTrueOrderByDisplayOrderAscNameAscIdAsc();
        Map<Long, List<com.digicart.catalog.category.entity.Category>> children = active.stream()
                .filter(category -> category.getParent() != null)
                .collect(Collectors.groupingBy(category -> category.getParent().getId()));
        return active.stream().filter(category -> category.getParent() == null)
                .map(category -> CategoryResponse.from(category, children.getOrDefault(category.getId(), List.of()).stream()
                        .map(child -> CategoryResponse.from(child, List.of())).toList()))
                .toList();
    }
}
