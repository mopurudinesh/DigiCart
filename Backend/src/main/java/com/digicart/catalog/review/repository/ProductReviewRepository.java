package com.digicart.catalog.review.repository;

import java.util.Optional;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.catalog.review.entity.ProductReview;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    interface ReviewSummary {
        Double getAverageRating();
        Long getReviewCount();
    }

    interface ProductRatingRow {
        Long getProductId();
        Double getAverageRating();
        Long getReviewCount();
    }

    @Query("select avg(review.rating) as averageRating, count(review.id) as reviewCount "
            + "from ProductReview review where review.product.id = :productId and review.visible = true")
    ReviewSummary summarize(@Param("productId") long productId);

    @Query("select review.product.id as productId, avg(review.rating) as averageRating, count(review.id) as reviewCount "
            + "from ProductReview review where review.product.id in :productIds and review.visible = true "
            + "group by review.product.id")
    List<ProductRatingRow> summarizeProducts(@Param("productIds") Collection<Long> productIds);

    @EntityGraph(attributePaths = "user")
    Page<ProductReview> findByProduct_IdAndVisibleTrue(long productId, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Optional<ProductReview> findByProduct_IdAndUser_IdAndVisibleTrue(long productId, long userId);

    boolean existsByProduct_IdAndUser_Id(long productId, long userId);

    @Override
    @EntityGraph(attributePaths = {"user", "product"})
    Page<ProductReview> findAll(Pageable pageable);

    @Query("select review from ProductReview review join fetch review.user join fetch review.product where review.id = :id")
    Optional<ProductReview> findWithUserAndProductById(@Param("id") long id);
}
