package com.digicart.catalog.product.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name="product_variants", uniqueConstraints=@UniqueConstraint(name="uk_variant_product_key",columnNames={"product_id","variant_key"}))
public class ProductVariant {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="product_id",nullable=false) private Product product;
    @Column(name="variant_key",nullable=false,length=64) private String variantKey;
    @Column(name="display_label",nullable=false,length=255) private String displayLabel;
    @Column(name="sku",length=100,unique=true) private String sku;
    @Column(name="option_values",nullable=false,columnDefinition="TEXT") private String optionValues;
    @Column(name="description",columnDefinition="TEXT") private String description;
    @Column(name="price",precision=19,scale=2) private BigDecimal price;
    @Column(name="stock",nullable=false) private int stock;
    @Column(name="image_url",length=2048) private String imageUrl;
    @Column(name="active",nullable=false) private boolean active=true;
    @Version @Column(name="version",nullable=false) private long version;

    protected ProductVariant() { }
    public ProductVariant(Product product,String variantKey,String displayLabel,String optionValues,
            String description,BigDecimal price,int stock,String imageUrl) {
        this.product=product; this.variantKey=variantKey; this.displayLabel=displayLabel;
        this.optionValues=optionValues; this.description=description; this.price=price; this.stock=stock; this.imageUrl=imageUrl;
    }
    public Long getId(){return id;} public Product getProduct(){return product;} public String getVariantKey(){return variantKey;}
    public String getSku(){return sku;} public void setSku(String sku){this.sku=sku;}
    public String getDisplayLabel(){return displayLabel;} public String getOptionValues(){return optionValues;}
    public String getDescription(){return description;} public BigDecimal getPrice(){return price;} public int getStock(){return stock;}
    public String getImageUrl(){return imageUrl;} public boolean isActive(){return active;}
    public void updateInventory(int stock,BigDecimal price,String description,String imageUrl,boolean active){this.stock=stock;this.price=price;this.description=description;this.imageUrl=imageUrl;this.active=active;}
}
