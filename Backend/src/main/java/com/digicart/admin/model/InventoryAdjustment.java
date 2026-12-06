package com.digicart.admin.model;

import java.time.LocalDateTime;
import com.digicart.auth.model.UserAccount;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.entity.ProductVariant;
import jakarta.persistence.*;

@Entity
@Table(name="inventory_adjustments")
public class InventoryAdjustment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="product_id",nullable=false) private Product product;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="variant_id") private ProductVariant variant;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="admin_user_id",nullable=false) private UserAccount admin;
    @Column(name="quantity_delta",nullable=false) private int quantityDelta;
    @Column(name="previous_stock",nullable=false) private int previousStock;
    @Column(name="resulting_stock",nullable=false) private int resultingStock;
    @Column(name="reason",nullable=false,length=240) private String reason;
    @Column(name="created_at",insertable=false,updatable=false) private LocalDateTime createdAt;
    protected InventoryAdjustment() { }
    public InventoryAdjustment(Product product,ProductVariant variant,UserAccount admin,int quantityDelta,int previousStock,int resultingStock,String reason) {
        this.product=product;this.variant=variant;this.admin=admin;this.quantityDelta=quantityDelta;this.previousStock=previousStock;this.resultingStock=resultingStock;this.reason=reason;
    }
    public Long getId(){return id;} public Product getProduct(){return product;} public ProductVariant getVariant(){return variant;}
    public UserAccount getAdmin(){return admin;} public int getQuantityDelta(){return quantityDelta;} public int getPreviousStock(){return previousStock;}
    public int getResultingStock(){return resultingStock;} public String getReason(){return reason;} public LocalDateTime getCreatedAt(){return createdAt;}
}
