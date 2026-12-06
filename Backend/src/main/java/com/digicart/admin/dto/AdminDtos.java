package com.digicart.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

public final class AdminDtos {
    private AdminDtos() { }
    public record ProductCreateRequest(
            @NotBlank @Size(max=200) String name,
            @Size(max=100) String sku,
            @Size(max=100) String brand,
            @NotBlank String description,
            @NotNull @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal price,
            @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal originalPrice,
            @Min(0) @Max(1000000) int stock,
            @NotNull @Positive long categoryId,
            @Size(max=12) List<@NotBlank @Size(max=2048) String> imageUrls,
            @Size(max=300) List<@Valid VariantCreateRequest> variants,
            @Size(max=80) Map<@NotBlank @Size(max=60) String,@Size(max=500) String> attributes,
            @Size(max=2048) String videoUrl) { }
    public record ProductUpdateRequest(@NotBlank @Size(max=200) String name,
            @Size(max=100) String sku, @Size(max=100) String brand, @NotBlank String description,
            @NotNull @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal price,
            @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal originalPrice,
            @NotNull @Positive long categoryId, @Size(max=12) List<@NotBlank @Size(max=2048) String> imageUrls,
            @Size(max=80) Map<@NotBlank @Size(max=60) String,@Size(max=500) String> attributes,
            @Size(max=300) List<@Valid VariantCreateRequest> variants, @Size(max=2048) String videoUrl) { }
    public record VariantCreateRequest(@NotEmpty @Size(max=6) Map<@NotBlank @Size(max=40) String,@NotBlank @Size(max=80) String> options,
            @Size(max=100) String sku,
            @Min(0) @Max(1000000) int stock,@DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal price,
            @Size(max=2000) String description,@Size(max=2048) String imageUrl) { }
    public record VariantUpdateRequest(@Min(0) @Max(1000000) int stock,@Size(max=100) String sku,
            @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal price,
            @Size(max=2000) String description,@Size(max=2048) String imageUrl,@NotNull Boolean active) { }
    public record VariantAdminView(long id,String label,String sku,Map<String,String> options,String description,
            BigDecimal price,int stock,String imageUrl,boolean active) { }
    public record ProductAdminView(long id, String name, String sku, String brand, String description, BigDecimal price, BigDecimal originalPrice, int stock,
            long categoryId, String categoryName, boolean active, List<String> imageUrls,List<VariantAdminView> variants, Map<String,String> attributes, String videoUrl) { }
    public record CategoryAttributeDefinition(@NotBlank @Pattern(regexp="[a-z][a-z0-9_]{0,59}") String key,
            @NotBlank @Size(max=80) String label, @NotBlank @Pattern(regexp="TEXT|NUMBER|SELECT|MULTI_SELECT|BOOLEAN") String type,
            boolean required, boolean filterable, @Size(max=30) String unit, @Size(max=60) List<@NotBlank @Size(max=80) String> options,
            boolean variantDimension, @Min(0) @Max(10000) int displayOrder) { }
    public record CategoryRequest(@NotBlank @Size(max=100) String name, @Size(max=2000) String description,
            @Size(max=2048) String imageUrl, Long parentId, @Min(0) @Max(100000) int displayOrder,
            @NotNull Boolean active, @Size(max=80) List<@Valid CategoryAttributeDefinition> attributes) { }
    public record CategoryAdminView(long id, String name, String description, String imageUrl,
            Long parentId, String parentName, int displayOrder, boolean active, long productCount,
            List<CategoryAttributeDefinition> attributes) { }
    public record BrandRequest(@NotBlank @Size(max=100) String name, @Size(max=2000) String description,
            @Size(max=2048) String logoUrl, @NotNull Boolean active) { }
    public record BrandStatusRequest(@NotNull Boolean active) { }
    public record BrandAdminView(long id, String name, String description, String logoUrl,
            boolean active, long productCount) { }
    public record UserAdminView(long id, String firstName, String lastName, String email, String role,
            boolean enabled, LocalDateTime createdAt) { }
    public record UserUpdateRequest(@NotBlank @Size(max=80) String firstName,
            @NotBlank @Size(max=80) String lastName,
            @NotBlank @Email @Size(max=254) String email,
            @NotNull Boolean enabled) { }
    public record CategorySales(String categoryName, long quantitySold, BigDecimal productRevenue) { }
    public record BusinessReport(String period, String timezone, BigDecimal grossRevenue,
            long successfulOrderCount, long quantitySold, List<CategorySales> categories) { }
    public record DashboardPeriod(String startDate, String endDate, BigDecimal revenue, long orderCount,
            BigDecimal averageOrderValue, long quantitySold, long customerCount, long returningCustomerCount) { }
    public record DailySales(String date, BigDecimal revenue, long orderCount) { }
    public record ProductPerformance(long productId, String productName, String categoryName,
            long quantitySold, BigDecimal revenue) { }
    public record RecentOrder(long orderId, String customerName, String status, BigDecimal totalAmount,
            String placedAt) { }
    public record LowStockProduct(long productId, String productName, String categoryName, int stock) { }
    public record InventoryAdjustmentRequest(@NotNull @Positive Long productId, Long variantId,
            @NotNull @Min(-1000000) @Max(1000000) Integer quantityDelta,
            @NotBlank @Size(max=240) String reason) { }
    public record InventoryAdjustmentView(long id,long productId,String productName,Long variantId,String variantLabel,
            int quantityDelta,int previousStock,int resultingStock,String reason,String adminName,LocalDateTime createdAt) { }
    public record InventorySummary(int lowStockThreshold,long activeProductCount, long lowStockCount, long outOfStockCount,
            List<LowStockProduct> lowStockProducts) { }
    public record DashboardResponse(int periodDays, String timezone, DashboardPeriod current,
            DashboardPeriod previous, List<DailySales> salesTrend, List<CategorySales> categories,
            List<ProductPerformance> topProducts, InventorySummary inventory, List<RecentOrder> recentOrders) { }
    public record PageResult<T>(List<T> items, int page, int size, long totalElements, int totalPages) { }
    public record FulfillmentStatusRequest(@NotBlank @Pattern(regexp="PROCESSING|SHIPPED|DELIVERED") String status,
            @Size(max=500) String note) { }
    public record OrderLineView(long id, Long productId, Long variantId, String productName,
            String variantLabel, String imageUrl, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) { }
    public record OrderEventView(long id, String fromStatus, String toStatus, String note,
            String actorName, LocalDateTime createdAt) { }
    public record AdminOrderView(long orderId, String paymentStatus, String fulfillmentStatus, String refundStatus,
            String couponCode,BigDecimal discountAmount,
            String customerName, String customerEmail, String customerPhone, String placedAt,
            LocalDateTime paidAt, BigDecimal subtotal, BigDecimal shippingAmount, BigDecimal platformFee,
            BigDecimal gstAmount, BigDecimal totalAmount, String currency, String providerOrderReference,
            String providerPaymentReference, String deliveryRecipientName, String deliveryPhone,
            String addressLine1, String addressLine2, String city, String state, String postalCode,
            String country, List<OrderLineView> items, List<OrderEventView> fulfillmentHistory) { }
    public record RefundAdminView(long orderId,String status,String providerRefundReference,
            BigDecimal amount,String message,LocalDateTime updatedAt) { }
    public record PaymentAdminView(long attemptId, long orderId, String customerName, String customerEmail,
            String provider, String paymentStatus, String providerOrderReference, String providerPaymentReference,
            BigDecimal amount, String currency, LocalDateTime createdAt, LocalDateTime reconciledAt) { }
    public record CouponRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{3,40}") String code,
            @NotBlank @Pattern(regexp="PERCENT|FIXED") String discountType,
            @NotNull @DecimalMin(value="0.01") @Digits(integer=10,fraction=2) BigDecimal discountValue,
            @NotNull @DecimalMin(value="0.00") @Digits(integer=17,fraction=2) BigDecimal minSubtotal,
            @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal maxDiscount,
            LocalDateTime startsAt,LocalDateTime endsAt,@Min(1) @Max(10000000) Integer usageLimit,
            @Min(1) @Max(100000) int perCustomerLimit,@NotNull Boolean active) { }
    public record CouponAdminView(long id,String code,String discountType,BigDecimal discountValue,
            BigDecimal minSubtotal,BigDecimal maxDiscount,LocalDateTime startsAt,LocalDateTime endsAt,
            Integer usageLimit,long usedCount,int perCustomerLimit,boolean active) { }
    public record CouponQuoteView(String code,BigDecimal subtotal,BigDecimal discountAmount,
            BigDecimal shippingAmount,BigDecimal platformFee,BigDecimal gstAmount,BigDecimal totalAmount) { }
    public record CouponCodeRequest(@NotBlank @Size(max=40) String code) { }
    public record CouponStatusRequest(@NotNull Boolean active) { }
    public record StoreSettingsRequest(@NotBlank @Size(max=80) String displayName,
            @NotBlank @Email @Size(max=254) String supportEmail,@Min(1) @Max(1000) int lowStockThreshold) { }
    public record StoreSettingsView(String displayName,String supportEmail,int lowStockThreshold,
            LocalDateTime updatedAt) { }
}
