package com.digicart.payment.service;

import java.util.List;
import java.util.Optional;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@Service
public class RazorpayJavaGateway implements RazorpayGateway {
    private final String keyId;
    private final String keySecret;

    public RazorpayJavaGateway(@Value("${digicart.razorpay.key-id:}") String keyId,
            @Value("${digicart.razorpay.key-secret:}") String keySecret) {
        this.keyId = keyId == null ? "" : keyId.trim();
        this.keySecret = keySecret == null ? "" : keySecret.trim();
    }

    @Override public String getPublicKeyId() { requireTestKeys(); return keyId; }

    @Override
    public ProviderOrder createOrder(long amountPaise, String receipt) {
        requireTestKeys();
        try {
            JSONObject request = new JSONObject();
            request.put("amount", amountPaise);
            request.put("currency", "INR");
            request.put("receipt", receipt);
            request.put("partial_payment", false);
            Order order = client().orders.create(request);
            return toProviderOrder(order);
        } catch (RazorpayException exception) {
            throw gatewayFailure(exception);
        }
    }

    @Override
    public Optional<ProviderOrder> findOrderByReceipt(String receipt) {
        requireTestKeys();
        try {
            JSONObject query = new JSONObject();
            query.put("receipt", receipt);
            query.put("count", 100);
            List<Order> orders = client().orders.fetchAll(query);
            return orders.stream().filter(order -> receipt.equals(order.get("receipt")))
                    .findFirst().map(this::toProviderOrder);
        } catch (RazorpayException exception) {
            throw gatewayFailure(exception);
        }
    }

    @Override
    public ProviderOrder fetchOrder(String providerOrderId) {
        requireTestKeys();
        try { return toProviderOrder(client().orders.fetch(providerOrderId)); }
        catch (RazorpayException exception) { throw gatewayFailure(exception); }
    }

    @Override
    public List<ProviderPayment> fetchPaymentsForOrder(String providerOrderId) {
        requireTestKeys();
        try {
            List<Payment> payments = client().orders.fetchPayments(providerOrderId);
            return payments.stream().map(this::toProviderPayment).toList();
        } catch (RazorpayException exception) {
            throw gatewayFailure(exception);
        }
    }

    @Override
    public ProviderPayment fetchPayment(String providerPaymentId) {
        requireTestKeys();
        try { return toProviderPayment(client().payments.fetch(providerPaymentId)); }
        catch (RazorpayException exception) { throw gatewayFailure(exception); }
    }

    @Override
    public ProviderRefund refundPayment(String providerPaymentId, long amountPaise, String idempotencyKey) {
        requireTestKeys();
        try {
            String auth = Base64.getEncoder().encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
            JSONObject payload = new JSONObject().put("amount", amountPaise).put("speed", "normal")
                    .put("receipt", idempotencyKey);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/payments/" + providerPaymentId + "/refund"))
                    .header("Authorization", "Basic " + auth)
                    .header("Content-Type", "application/json")
                    .header("X-Refund-Idempotency", idempotencyKey)
                    .timeout(java.time.Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();
            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject json = new JSONObject(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300)
                throw new IllegalStateException("Razorpay refund was not accepted.");
            return new ProviderRefund(json.getString("id"), json.getString("payment_id"), json.getLong("amount"),
                    json.optString("status", "pending"));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Razorpay refund status is uncertain.");
        } catch (Exception exception) {
            throw new IllegalStateException("Razorpay refund status is uncertain.");
        }
    }

    @Override
    public boolean verifyCheckoutSignature(String storedProviderOrderId, String paymentId, String signature) {
        requireTestKeys();
        JSONObject attributes = new JSONObject();
        attributes.put("razorpay_order_id", storedProviderOrderId);
        attributes.put("razorpay_payment_id", paymentId);
        attributes.put("razorpay_signature", signature);
        try { return Utils.verifyPaymentSignature(attributes, keySecret); }
        catch (RazorpayException | RuntimeException exception) { return false; }
    }

    private RazorpayClient client() {
        try { return new RazorpayClient(keyId, keySecret); }
        catch (RazorpayException exception) { throw gatewayFailure(exception); }
    }

    private void requireTestKeys() {
        if (keyId.isBlank() || keySecret.isBlank()) {
            throw new PaymentProblem(HttpStatus.SERVICE_UNAVAILABLE, "PAYMENT_NOT_CONFIGURED",
                    "Razorpay test keys are not configured on the backend.");
        }
        if (!keyId.startsWith("rzp_test_")) {
            throw new PaymentProblem(HttpStatus.SERVICE_UNAVAILABLE, "TEST_MODE_ONLY",
                    "DigiCart checkout accepts Razorpay Test Mode keys only.");
        }
    }

    private ProviderOrder toProviderOrder(Order order) {
        JSONObject json = order.toJson();
        return new ProviderOrder(json.getString("id"), json.getLong("amount"), json.getString("currency"),
                json.has("receipt") && !json.isNull("receipt") ? json.getString("receipt") : null,
                json.getString("status"));
    }

    private ProviderPayment toProviderPayment(Payment payment) {
        JSONObject json = payment.toJson();
        return new ProviderPayment(json.getString("id"), json.has("order_id") && !json.isNull("order_id")
                ? json.getString("order_id") : null, json.getLong("amount"), json.getString("currency"),
                json.getString("status"), json.has("captured") && json.getBoolean("captured"));
    }

    private PaymentProblem gatewayFailure(RazorpayException exception) {
        return new PaymentProblem(HttpStatus.BAD_GATEWAY, "PAYMENT_GATEWAY_UNAVAILABLE",
                "Razorpay could not confirm the request. DigiCart has retained the checkout for reconciliation.");
    }
}
