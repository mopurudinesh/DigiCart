package com.digicart.catalog.review.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.digicart.auth.model.UserAccount;
import com.digicart.catalog.product.entity.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_reviews")
public class ProductReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @Column(name = "rating", nullable = false)
    private int rating;

    @Column(name = "review_text", length = 2000, nullable = false)
    private String reviewText;

    @Column(name = "media_urls", columnDefinition = "TEXT")
    private String mediaUrls;

    @Column(name = "visible", nullable = false)
    private boolean visible = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected ProductReview() { }

    public ProductReview(Product product, UserAccount user, int rating, String reviewText) {
        this(product, user, rating, reviewText, null);
    }

    public ProductReview(Product product, UserAccount user, int rating, String reviewText, String mediaUrls) {
        this.product = product;
        this.user = user;
        this.rating = rating;
        this.reviewText = reviewText;
        this.mediaUrls = mediaUrls;
        this.visible = true;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public UserAccount getUser() { return user; }
    public int getRating() { return rating; }
    public String getReviewText() { return reviewText; }
    public java.util.List<String> getMediaUrls() {
        if (mediaUrls == null || mediaUrls.isBlank()) return java.util.List.of();
        return java.util.Arrays.stream(mediaUrls.split("\\n")).filter(value -> !value.isBlank()).toList();
    }
    public boolean isVisible() { return visible; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void update(int rating, String reviewText, String mediaUrls) { this.rating = rating; this.reviewText = reviewText; this.mediaUrls = mediaUrls; }
    public void setVisible(boolean visible) { this.visible = visible; }
}
