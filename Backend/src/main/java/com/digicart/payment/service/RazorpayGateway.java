package com.digicart.payment.service;

import java.util.List;
import java.util.Optional;

public interface RazorpayGateway {
    record ProviderOrder(String id, long amountPaise, String currency, String receipt, String status) { }
    record ProviderPayment(String id, String orderId, long amountPaise, String currency,
            String status, boolean captured) { }
    record ProviderRefund(String id, String paymentId, long amountPaise, String status) { }

    String getPublicKeyId();
    ProviderOrder createOrder(long amountPaise, String receipt);
    Optional<ProviderOrder> findOrderByReceipt(String receipt);
    ProviderOrder fetchOrder(String providerOrderId);
    List<ProviderPayment> fetchPaymentsForOrder(String providerOrderId);
    ProviderPayment fetchPayment(String providerPaymentId);
    ProviderRefund refundPayment(String providerPaymentId, long amountPaise, String idempotencyKey);
    boolean verifyCheckoutSignature(String storedProviderOrderId, String paymentId, String signature);
}
