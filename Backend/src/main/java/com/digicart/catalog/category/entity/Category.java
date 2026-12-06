package com.digicart.catalog.category.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;

@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false, unique = true)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    @Column(name = "attribute_schema", columnDefinition = "TEXT")
    private String attributeSchema;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    protected Category() { }

    public Category(String name, String description, boolean active) {
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public Category(String name, String description, boolean active, Category parent, int displayOrder) {
        this.name = name;
        this.description = description;
        this.active = active;
        this.parent = parent;
        this.displayOrder = displayOrder;
    }

    public Category(String name, String description, String imageUrl, boolean active, Category parent, int displayOrder) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.active = active;
        this.parent = parent;
        this.displayOrder = displayOrder;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public String getAttributeSchema() { return attributeSchema; }
    public Category getParent() { return parent; }
    public boolean isActive() { return active; }
    public int getDisplayOrder() { return displayOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void update(String name, String description, String imageUrl, Category parent, int displayOrder) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.parent = parent;
        this.displayOrder = displayOrder;
    }
    public void setActive(boolean active) { this.active = active; }
    public void setAttributeSchema(String attributeSchema) { this.attributeSchema = attributeSchema; }
}
