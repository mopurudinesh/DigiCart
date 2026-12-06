package com.digicart.admin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.admin.dto.AdminReviewDtos.ReviewPage;
import com.digicart.admin.dto.AdminReviewDtos.ReviewView;
import com.digicart.admin.model.AdminAuditEvent;
import com.digicart.admin.repository.AdminAuditEventRepository;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.catalog.review.entity.ProductReview;
import com.digicart.catalog.review.repository.ProductReviewRepository;

@Service
public class AdminReviewService {
    private final ProductReviewRepository reviews;
    private final UserAccountRepository users;
    private final AdminAuditEventRepository audit;

    public AdminReviewService(ProductReviewRepository reviews, UserAccountRepository users,
            AdminAuditEventRepository audit) {
        this.reviews = reviews;
        this.users = users;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public ReviewPage list(int page, int size) {
        if (page < 0 || size < 1 || size > 50)
            throw new AdminProblem(HttpStatus.BAD_REQUEST, "INVALID_PAGE", "Page must be non-negative and size must be between 1 and 50.");
        Page<ProductReview> result = reviews.findAll(PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))));
        return new ReviewPage(result.getContent().stream().map(AdminReviewService::toView).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public ReviewView setVisibility(long reviewId, boolean visible, AuthenticatedUser actor) {
        ProductReview review = reviews.findWithUserAndProductById(reviewId)
                .orElseThrow(() -> new AdminProblem(HttpStatus.NOT_FOUND, "REVIEW_NOT_FOUND", "Review not found."));
        if (review.isVisible() != visible) {
            review.setVisible(visible);
            var admin = users.findById(actor.id()).orElseThrow(
                    () -> new AdminProblem(HttpStatus.UNAUTHORIZED, "ADMIN_SESSION_INVALID", "Administrator session is no longer valid."));
            audit.save(new AdminAuditEvent(admin, "PRODUCT_REVIEW", reviewId,
                    visible ? "RESTORE" : "HIDE", "{}"));
        }
        return toView(review);
    }

    private static ReviewView toView(ProductReview review) {
        var user = review.getUser();
        String customer = (user.getFirstName() + " " + user.getLastName()).trim();
        return new ReviewView(review.getId(), review.getProduct().getId(), review.getProduct().getName(),
                customer, review.getRating(), review.getReviewText(), review.isVisible(), review.getCreatedAt());
    }
}
