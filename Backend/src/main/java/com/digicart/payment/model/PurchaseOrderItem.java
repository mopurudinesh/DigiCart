package com.digicart.payment.model;

import java.math.BigDecimal;

import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.entity.ProductVariant;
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
@Table(name = "order_items")
public class PurchaseOrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private PurchaseOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    @Column(name = "product_name", length = 200, nullable = false)
    private String productName;

    @Column(name = "variant_label", length = 255)
    private String variantLabel;

    @Column(name = "variant_options", columnDefinition = "TEXT")
    private String variantOptions;

    @Column(name = "product_description", columnDefinition = "TEXT", nullable = false)
    private String productDescription;

    @Column(name = "product_image_url", length = 2048)
    private String productImageUrl;

    @Column(name = "category_name", length = 100, nullable = false)
    private String categoryName;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "unit_price", precision = 19, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "line_total", precision = 19, scale = 2, nullable = false)
    private BigDecimal lineTotal;

    protected PurchaseOrderItem() { }

    public PurchaseOrderItem(PurchaseOrder order, Product product, String imageUrl, int quantity) {
        this(order,product,null,imageUrl,quantity);
    }

    public PurchaseOrderItem(PurchaseOrder order, Product product, ProductVariant variant, String imageUrl, int quantity) {
        this.order = order;
        this.product = product;
        this.variant = variant;
        this.productName = product.getName();
        this.variantLabel = variant==null?null:variant.getDisplayLabel();
        this.variantOptions = variant==null?null:variant.getOptionValues();
        this.productDescription = variant!=null&&variant.getDescription()!=null?variant.getDescription():product.getDescription();
        this.productImageUrl = variant!=null&&variant.getImageUrl()!=null?variant.getImageUrl():imageUrl;
        this.categoryName = product.getCategory().getName();
        this.quantity = quantity;
        this.unitPrice = variant!=null&&variant.getPrice()!=null?variant.getPrice():product.getPrice();
        this.lineTotal = this.unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public PurchaseOrder getOrder() { return order; }
    public Long getProductId() { return product == null ? null : product.getId(); }
    public Long getVariantId() { return variant == null ? null : variant.getId(); }
    public String getVariantLabel() { return variantLabel; }
    public String getVariantOptions() { return variantOptions; }
    public String getProductName() { return productName; }
    public String getProductDescription() { return productDescription; }
    public String getProductImageUrl() { return productImageUrl; }
    public String getCategoryName() { return categoryName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getLineTotal() { return lineTotal; }
}
