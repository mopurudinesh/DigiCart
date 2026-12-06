package com.digicart.account.model;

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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "customer_wishlist_items", uniqueConstraints =
        @UniqueConstraint(name = "uk_wishlist_user_product", columnNames = {"user_id", "product_id"}))
public class CustomerWishlistItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "created_at", insertable = false, updatable = false)
    private java.time.LocalDateTime createdAt;

    protected CustomerWishlistItem() { }
    public CustomerWishlistItem(UserAccount user, Product product) { this.user=user; this.product=product; }
    public Long getId() { return id; }
    public UserAccount getUser() { return user; }
    public Product getProduct() { return product; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
}
