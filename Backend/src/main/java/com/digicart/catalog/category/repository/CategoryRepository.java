package com.digicart.catalog.category.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digicart.catalog.category.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByActiveTrueOrderByNameAscIdAsc();
    List<Category> findByActiveTrueOrderByDisplayOrderAscNameAscIdAsc();
    java.util.Optional<Category> findByIdAndActiveTrue(long id);
    List<Category> findAllByOrderByDisplayOrderAscNameAscIdAsc();
    java.util.Optional<Category> findByIdAndActiveTrueAndParentIsNull(long id);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, long id);
    long countByParent_IdAndActiveTrue(long parentId);
    long countByParent_Id(long parentId);
    List<Category> findAllByParent_IdOrderByDisplayOrderAscNameAscIdAsc(long parentId);
    java.util.Optional<Category> findByNameIgnoreCaseAndActiveTrue(String name);
}
