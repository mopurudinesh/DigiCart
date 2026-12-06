package com.digicart.payment.dto;

import java.math.BigDecimal;
import java.util.List;

public final class CheckoutDtos {
    private CheckoutDtos() { }
    public record CheckoutItem(long productId, String name, String variantLabel,String imageUrl, int quantity,
            BigDecimal unitPrice, BigDecimal lineTotal) { }
    public record CheckoutResponse(long orderId, String razorpayOrderId, long amountPaise, String currency,
            String keyId, BigDecimal subtotal, BigDecimal shippingAmount, BigDecimal platformFee,
            BigDecimal gstAmount, String couponCode, BigDecimal discountAmount, BigDecimal totalAmount, List<CheckoutItem> items,
            String customerName, String customerEmail, String customerPhone, String status,
            String deliveryRecipientName, String deliveryPhoneNumber, String deliveryAddressLine1,
            String deliveryAddressLine2, String deliveryCity, String deliveryState,
            String deliveryPostalCode, String deliveryCountry) { }
    public record VerifyRequest(long orderId, String razorpay_order_id, String razorpay_payment_id,
            String razorpay_signature) { }
    public record PaymentStatus(long orderId, String status, BigDecimal totalAmount, String message) { }
}
