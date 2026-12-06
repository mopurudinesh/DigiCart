package com.digicart.catalog.product.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.digicart.catalog.category.entity.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Column(name = "sku", length = 100, unique = true)
    private String sku;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "attribute_values", columnDefinition = "TEXT")
    private String attributeValues;

    @Column(name = "video_url", length = 2048)
    private String videoUrl;

    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "price", precision = 19, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(name = "original_price", precision = 19, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "stock", nullable = false)
    private int stock;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    protected Product() { }

    public Product(Category category, String name, String description, BigDecimal price, int stock, boolean active) {
        this(category, name, null, description, price, null, stock, active);
    }

    public Product(Category category, String name, String brand, String description, BigDecimal price,
            BigDecimal originalPrice, int stock, boolean active) {
        this.category = category;
        this.name = name;
        this.brand = brand;
        this.description = description;
        this.price = price;
        this.originalPrice = originalPrice;
        this.stock = stock;
        this.active = active;
    }

    public Long getId() { return id; }
    public Category getCategory() { return category; }
    public String getName() { return name; }
    public String getSku() { return sku; }
    public String getBrand() { return brand; }
    public String getAttributeValues() { return attributeValues; }
    public String getVideoUrl() { return videoUrl; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public int getStock() { return stock; }
    public boolean isActive() { return active; }
    public long getVersion() { return version; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void deactivate() { this.active = false; }
    public void adjustStock(int delta) { this.stock += delta; }
    public void updateCatalog(Category category, String name, String sku, String brand, String description,
            BigDecimal price, BigDecimal originalPrice, String videoUrl) {
        this.category = category;
        this.name = name;
        this.sku = sku;
        this.brand = brand;
        this.description = description;
        this.price = price;
        this.originalPrice = originalPrice;
        this.videoUrl = videoUrl;
    }
    public void setAttributeValues(String attributeValues) { this.attributeValues = attributeValues; }
}
