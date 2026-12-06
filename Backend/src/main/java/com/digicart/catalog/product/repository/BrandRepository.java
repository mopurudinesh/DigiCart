package com.digicart.catalog.product.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digicart.catalog.product.entity.Brand;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<Brand> findAllByOrderByNameAscIdAsc();
    List<Brand> findByActiveTrueOrderByNameAscIdAsc();
    Optional<Brand> findByIdAndActiveTrue(long id);
    Optional<Brand> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, long id);
}
