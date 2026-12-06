package com.digicart.catalog.category.controller;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.digicart.catalog.category.dto.CategoryResponse;
import com.digicart.catalog.category.service.CategoryCatalogService;

@RestController
@RequestMapping("/api/categories")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CategoryController {
    private final CategoryCatalogService catalog;

    public CategoryController(CategoryCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<CategoryResponse> getCategories() {
        return catalog.getActiveCategories();
    }
}
