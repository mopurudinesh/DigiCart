package com.digicart.orders.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class OrderDtos {
    private OrderDtos() { }

    public record OrderItemResponse(long lineId, String productName,String variantLabel,
            String productDescription, String imageUrl, String categoryName, int quantity,
            BigDecimal unitPrice, BigDecimal lineTotal) { }

    public record OrderResponse(long orderId, String status, LocalDateTime placedAt,
            LocalDateTime paidAt, String currency, BigDecimal subtotal, BigDecimal shippingAmount,
            BigDecimal platformFee, BigDecimal gstAmount, BigDecimal totalAmount,
            int itemCount, List<OrderItemResponse> items, String deliveryRecipientName,
            String deliveryPhoneNumber, String deliveryAddressLine1, String deliveryAddressLine2,
            String deliveryCity, String deliveryState, String deliveryPostalCode, String deliveryCountry) { }

    public record OrderPageResponse(List<OrderResponse> orders, int page, int size,
            long totalItems, int totalPages, boolean hasNext) { }
}
