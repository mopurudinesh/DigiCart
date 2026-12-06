package com.digicart.catalog.category.dto;

import com.digicart.catalog.category.entity.Category;
import java.util.List;

public record CategoryResponse(long id, String name, String description, String imageUrl, Long parentId, List<CategoryResponse> children) {
    public static CategoryResponse from(Category category, List<CategoryResponse> children) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(), category.getImageUrl(),
                category.getParent() == null ? null : category.getParent().getId(), children);
    }
}
