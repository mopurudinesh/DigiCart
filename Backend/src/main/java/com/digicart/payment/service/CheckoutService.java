package com.digicart.payment.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.digicart.auth.model.UserAccount;
import com.digicart.admin.service.CouponPromotionService;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.account.model.CustomerAddress;
import com.digicart.account.repository.CustomerAddressRepository;
import com.digicart.cart.dto.CartResponse;
import com.digicart.cart.entity.CartItem;
import com.digicart.cart.repository.CartItemRepository;
import com.digicart.cart.service.CartService;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.ProductImageRepository.ProductImageRow;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.product.repository.ProductVariantRepository;
import com.digicart.catalog.product.entity.ProductVariant;
import com.digicart.payment.dto.CheckoutDtos.CheckoutItem;
import com.digicart.payment.dto.CheckoutDtos.CheckoutResponse;
import com.digicart.payment.dto.CheckoutDtos.PaymentStatus;
import com.digicart.payment.dto.CheckoutDtos.VerifyRequest;
import com.digicart.payment.model.PaymentAttempt;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.model.PurchaseOrderItem;
import com.digicart.payment.repository.PaymentAttemptRepository;
import com.digicart.payment.repository.PurchaseOrderItemRepository;
import com.digicart.payment.repository.PurchaseOrderRepository;

@Service
public class CheckoutService {
    private final UserAccountRepository users;
    private final CustomerAddressRepository addresses;
    private final CartItemRepository cartItems;
    private final ProductRepository products;
    private final ProductVariantRepository variants;
    private final ProductImageRepository images;
    private final PurchaseOrderRepository orders;
    private final PurchaseOrderItemRepository orderItems;
    private final PaymentAttemptRepository attempts;
    private final CartService cartService;
    private final RazorpayGateway gateway;
    private final TransactionTemplate transactions;
    private final CouponPromotionService promotions;

    @Autowired
    public CheckoutService(UserAccountRepository users, CustomerAddressRepository addresses, CartItemRepository cartItems, ProductRepository products,
            ProductImageRepository images, ProductVariantRepository variants,PurchaseOrderRepository orders, PurchaseOrderItemRepository orderItems,
            PaymentAttemptRepository attempts, CartService cartService, RazorpayGateway gateway,
            CouponPromotionService promotions,org.springframework.transaction.PlatformTransactionManager transactionManager) {
        this.users = users; this.addresses=addresses; this.cartItems = cartItems; this.products = products; this.images = images; this.variants=variants;
        this.orders = orders; this.orderItems = orderItems; this.attempts = attempts;
        this.cartService = cartService; this.gateway = gateway;
        this.promotions=promotions;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    public CheckoutService(UserAccountRepository users, CustomerAddressRepository addresses, CartItemRepository cartItems, ProductRepository products,
            ProductImageRepository images, ProductVariantRepository variants,PurchaseOrderRepository orders, PurchaseOrderItemRepository orderItems,
            PaymentAttemptRepository attempts, CartService cartService, RazorpayGateway gateway,
            org.springframework.transaction.PlatformTransactionManager transactionManager) {
        this(users,addresses,cartItems,products,images,variants,orders,orderItems,attempts,cartService,gateway,null,transactionManager);
    }

    public CheckoutResponse create(long userId, String idempotencyKey, long addressId,String couponCode) {
        String keyId = gateway.getPublicKeyId();
        try { UUID.fromString(idempotencyKey); }
        catch (Exception ex) { throw problem(HttpStatus.BAD_REQUEST, "INVALID_IDEMPOTENCY_KEY", "Checkout needs a valid request key. Please try again."); }
        Prepared prepared = transactions.execute(status -> prepare(userId, idempotencyKey, addressId,couponCode));
        if (prepared.existing()) {
            RazorpayGateway.ProviderOrder remote = prepared.providerOrderId() == null
                    ? gateway.findOrderByReceipt(receipt(prepared.orderId())).orElseThrow(() -> problem(HttpStatus.CONFLICT,
                            "CHECKOUT_RECONCILIATION_REQUIRED", "This checkout is being checked. Please refresh its status before trying again."))
                    : gateway.fetchOrder(prepared.providerOrderId());
            if (!receipt(prepared.orderId()).equals(remote.receipt()) || remote.amountPaise() != prepared.amountPaise()
                    || !"INR".equals(remote.currency())) {
                throw problem(HttpStatus.CONFLICT, "CHECKOUT_RECONCILIATION_REQUIRED", "The saved checkout could not be safely matched. Please contact support.");
            }
            if ("paid".equalsIgnoreCase(remote.status())) {
                reconcile(userId, prepared.orderId());
                throw problem(HttpStatus.CONFLICT, "CHECKOUT_ALREADY_PAID", "Payment was already received and is being confirmed.");
            }
            attachOrderTx(prepared.orderId(), remote.id());
            return response(prepared, remote.id(), keyId);
        }
        try {
            RazorpayGateway.ProviderOrder remote = gateway.createOrder(prepared.amountPaise(), receipt(prepared.orderId()));
            if (!receipt(prepared.orderId()).equals(remote.receipt()) || remote.amountPaise() != prepared.amountPaise()
                    || !"INR".equals(remote.currency())) throw new IllegalStateException("Provider order mismatch");
            attachOrderTx(prepared.orderId(), remote.id());
            return response(prepared, remote.id(), keyId);
        } catch (PaymentProblem ex) {
            markReconciliationTx(prepared.orderId());
            throw ex;
        } catch (RuntimeException ex) {
            markReconciliationTx(prepared.orderId());
            throw problem(HttpStatus.BAD_GATEWAY, "CHECKOUT_RECONCILIATION_REQUIRED", "The payment service response is unclear. Your cart and reserved items are safe while we check it.");
        }
    }

    protected Prepared prepare(long userId, String key, long addressId,String couponCode) {
        UserAccount user = users.findByIdForCartUpdate(userId).orElseThrow(() -> problem(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", "Customer account not found."));
        PaymentAttempt existing = attempts.findByIdempotencyKey(key).orElse(null);
        if (existing != null) {
            if (!existing.getOrder().getUser().getId().equals(userId)) throw problem(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED", "This checkout request key has already been used.");
            PurchaseOrder order = existing.getOrder();
            if (!java.util.Objects.equals(order.getDeliveryAddressId(), addressId)) throw problem(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED", "This checkout request key belongs to a different delivery address.");
            if (!"PENDING".equals(order.getStatus())) throw problem(HttpStatus.CONFLICT, "CHECKOUT_ALREADY_FINISHED", "This checkout has already finished. Refresh your cart to continue.");
            return snapshot(order, existing, user, true);
        }

        PurchaseOrder activeCheckout = orders.findFirstByUser_IdAndStatusOrderByCreatedAtDesc(userId, "PENDING")
                .filter(PurchaseOrder::isInventoryReservationActive).orElse(null);
        if (activeCheckout != null) {
            if (!java.util.Objects.equals(activeCheckout.getDeliveryAddressId(), addressId))
                throw problem(HttpStatus.CONFLICT, "CHECKOUT_ADDRESS_MISMATCH", "A payment is already open for a different address. Close or cancel it before starting another checkout.");
            PaymentAttempt activeAttempt = attempts.findFirstByOrder_IdOrderByIdDesc(activeCheckout.getId()).orElse(null);
            if (activeAttempt != null) return snapshot(activeCheckout, activeAttempt, user, true);
        }

        CustomerAddress deliveryAddress = addresses.findByIdAndUser_Id(addressId, userId)
                .orElseThrow(() -> problem(HttpStatus.BAD_REQUEST, "DELIVERY_ADDRESS_REQUIRED", "Choose one of your saved delivery addresses."));

        List<CartItem> current = cartItems.findAllByUser_IdOrderByCreatedAtAscIdAsc(userId);
        if (current.isEmpty()) throw problem(HttpStatus.CONFLICT, "CART_EMPTY", "Your cart is empty.");
        Map<Long, List<CartItem>> byProduct = new HashMap<>();
        for (CartItem item : current) byProduct.computeIfAbsent(item.getProduct().getId(),ignored->new ArrayList<>()).add(item);
        List<Long> sortedIds = current.stream().map(item -> item.getProduct().getId()).distinct().sorted().toList();
        List<Product> locked = new ArrayList<>();
        for (long id : sortedIds) {
            Product p = products.findByIdForCheckoutUpdate(id).orElseThrow(() -> problem(HttpStatus.CONFLICT, "PRODUCT_UNAVAILABLE", "A product in your cart is no longer available."));
            if (!p.isActive() || !p.getCategory().isActive()) throw problem(HttpStatus.CONFLICT, "PRODUCT_UNAVAILABLE", "A product in your cart is no longer available.");
            int totalQuantity=byProduct.get(id).stream().mapToInt(CartItem::getQuantity).sum();
            if (p.getStock() < totalQuantity) throw problem(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", p.getName() + " no longer has enough stock.");
            for(CartItem line:byProduct.get(id)) if(line.getVariant()!=null&&(!line.getVariant().isActive()||line.getVariant().getStock()<line.getQuantity()))
                throw problem(HttpStatus.CONFLICT,"PRODUCT_OPTION_UNAVAILABLE",p.getName()+" no longer has enough stock in the selected option.");
            locked.add(p);
        }
        CartResponse totals = cartService.get(userId);
        if (totals.grandTotal().signum() <= 0) throw problem(HttpStatus.CONFLICT, "INVALID_CHECKOUT_TOTAL", "The checkout total must be greater than zero.");
        CouponPromotionService.CouponReservation promotion=promotions==null?null:promotions.reserve(userId,couponCode,totals.subtotal());
        BigDecimal discount=promotion==null?BigDecimal.ZERO.setScale(2):promotion.discount();
        BigDecimal taxableSubtotal=totals.subtotal().subtract(discount);
        BigDecimal gst=totals.subtotal().signum()==0?BigDecimal.ZERO.setScale(2):totals.gstAmount().multiply(taxableSubtotal)
                .divide(totals.subtotal(),2,java.math.RoundingMode.HALF_UP);
        BigDecimal total=taxableSubtotal.add(totals.shippingAmount()).add(totals.platformFee()).add(gst);
        PurchaseOrder order = orders.save(new PurchaseOrder(user, totals.subtotal(), totals.shippingAmount(),
                totals.platformFee(), gst, total, LocalDateTime.now().plusMinutes(15)));
        order.setDeliveryAddress(deliveryAddress);
        if(promotion!=null)promotions.attachReservation(promotion,userId,order);
        List<Long> ids = locked.stream().map(Product::getId).toList();
        Map<Long, String> imageMap = new HashMap<>();
        for (ProductImageRow image : images.findCatalogImageUrls(ids)) imageMap.putIfAbsent(image.getProductId(), image.getImageUrl());
        for (Product p : locked) for(CartItem cartLine:byProduct.get(p.getId())) {
            int quantity=cartLine.getQuantity(); ProductVariant variant=cartLine.getVariant();
            if(variant!=null&&variants.reserveStock(variant.getId(),quantity)!=1) throw problem(HttpStatus.CONFLICT,"INSUFFICIENT_STOCK","Stock changed for a selected product option. Please review your cart.");
            if (products.reserveStock(p.getId(), quantity) != 1) throw problem(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "Stock changed during checkout. Please review your cart.");
            orderItems.save(new PurchaseOrderItem(order,p,variant,imageMap.get(p.getId()),quantity));
        }
        order.reserveInventory();
        PaymentAttempt attempt = attempts.save(new PaymentAttempt(order, total, key));
        return snapshot(order, attempt, user, false);
    }

    protected void attachOrder(long orderId, String providerOrderId) {
        PurchaseOrder order = orders.findByIdForUpdate(orderId).orElseThrow(() -> problem(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Checkout not found."));
        PaymentAttempt attempt = attempts.findForUpdateByOrderId(orderId).orElseThrow();
        if (order.getRazorpayOrderId() != null && !order.getRazorpayOrderId().equals(providerOrderId)) throw problem(HttpStatus.CONFLICT, "PROVIDER_ORDER_MISMATCH", "This checkout is already linked to a different payment request.");
        order.attachRazorpayOrder(providerOrderId); attempt.attachProviderOrder(providerOrderId);
    }

    protected void markReconciliation(long orderId) {
        attempts.findForUpdateByOrderId(orderId).ifPresent(PaymentAttempt::markNeedsReconciliation);
    }

    public PaymentStatus verify(long userId, VerifyRequest request) {
        PurchaseOrder order = orders.findByIdAndUser_Id(request.orderId(), userId).orElseThrow(() -> problem(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Checkout not found."));
        if ("SUCCESS".equals(order.getStatus())) {
            if (order.getRazorpayPaymentId() != null && order.getRazorpayPaymentId().equals(request.razorpay_payment_id())) return status(order, "Payment confirmed.");
            throw problem(HttpStatus.CONFLICT, "ORDER_ALREADY_PAID", "This checkout has already been paid.");
        }
        if (!"PENDING".equals(order.getStatus()) || order.getRazorpayOrderId() == null || !order.getRazorpayOrderId().equals(request.razorpay_order_id())) throw problem(HttpStatus.CONFLICT, "PAYMENT_ORDER_MISMATCH", "The payment does not match this checkout.");
        if (!gateway.verifyCheckoutSignature(order.getRazorpayOrderId(), request.razorpay_payment_id(), request.razorpay_signature())) throw problem(HttpStatus.BAD_REQUEST, "INVALID_PAYMENT_SIGNATURE", "Payment could not be verified. Your cart is unchanged.");
        RazorpayGateway.ProviderPayment payment = gateway.fetchPayment(request.razorpay_payment_id());
        verifyProviderPayment(order, payment);
        if (!payment.captured() || !"captured".equalsIgnoreCase(payment.status())) throw problem(HttpStatus.CONFLICT, "PAYMENT_NOT_CAPTURED", "Payment is not captured yet. DigiCart will check its status shortly.");
        transactions.executeWithoutResult(tx -> confirmCaptured(order.getId(), payment));
        return new PaymentStatus(order.getId(), "SUCCESS", order.getTotalAmount(), "Payment confirmed.");
    }

    public PaymentStatus reconcile(long userId, long orderId) {
        PurchaseOrder order = orders.findByIdAndUser_Id(orderId, userId).orElseThrow(() -> problem(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Checkout not found."));
        if ("SUCCESS".equals(order.getStatus())) return status(order, "Payment confirmed.");
        if (order.getRazorpayOrderId() == null) {
            RazorpayGateway.ProviderOrder remote = gateway.findOrderByReceipt(receipt(orderId)).orElse(null);
            if (remote == null) return status(order, "Payment status is still being checked. Your cart is unchanged.");
            if (remote.amountPaise() != paise(order.getTotalAmount()) || !"INR".equals(remote.currency()) || !receipt(orderId).equals(remote.receipt())) throw problem(HttpStatus.CONFLICT, "PROVIDER_ORDER_MISMATCH", "The payment could not be matched safely.");
            attachOrderTx(orderId, remote.id()); order = orders.findByIdAndUser_Id(orderId, userId).orElseThrow();
        }
        List<RazorpayGateway.ProviderPayment> payments = gateway.fetchPaymentsForOrder(order.getRazorpayOrderId());
        for (RazorpayGateway.ProviderPayment payment : payments) {
            verifyProviderPayment(order, payment);
            if (payment.captured() && "captured".equalsIgnoreCase(payment.status())) {
                transactions.executeWithoutResult(tx -> confirmCaptured(orderId, payment));
                return new PaymentStatus(orderId, "SUCCESS", order.getTotalAmount(), "Payment confirmed.");
            }
        }
        if (!payments.isEmpty() && payments.stream().allMatch(p -> "failed".equalsIgnoreCase(p.status()))) {
            transactions.executeWithoutResult(tx -> releaseCheckout(orderId, "FAILED"));
            return new PaymentStatus(orderId, "FAILED", order.getTotalAmount(), "Payment did not complete. The reserved stock is released and your cart is unchanged.");
        }
        return status(order, "Payment is not confirmed yet. Your cart is unchanged and the status can be checked again.");
    }

    public PaymentStatus cancel(long userId, long orderId) {
        PurchaseOrder order = orders.findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> problem(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Checkout not found."));
        if ("SUCCESS".equals(order.getStatus())) return status(order, "Payment was received and confirmed.");
        if (!"PENDING".equals(order.getStatus())) return status(order, "This checkout is already closed. Your cart is unchanged.");
        if (order.getRazorpayOrderId() == null) {
            RazorpayGateway.ProviderOrder remote = gateway.findOrderByReceipt(receipt(orderId)).orElse(null);
            if (remote == null) {
                transactions.executeWithoutResult(tx -> releaseCheckout(orderId, "CANCELLED"));
                return new PaymentStatus(orderId, "CANCELLED", order.getTotalAmount(), "Checkout cancelled. Your cart is unchanged and you can start a fresh checkout.");
            }
            if (remote.amountPaise() != paise(order.getTotalAmount()) || !"INR".equals(remote.currency()) || !receipt(orderId).equals(remote.receipt()))
                throw problem(HttpStatus.CONFLICT, "PROVIDER_ORDER_MISMATCH", "The payment could not be matched safely; checkout remains pending.");
            attachOrderTx(orderId, remote.id());
            order = orders.findByIdAndUser_Id(orderId, userId).orElseThrow();
        }
        List<RazorpayGateway.ProviderPayment> payments = gateway.fetchPaymentsForOrder(order.getRazorpayOrderId());
        for (RazorpayGateway.ProviderPayment payment : payments) {
            verifyProviderPayment(order, payment);
            if (payment.captured() && "captured".equalsIgnoreCase(payment.status())) {
                transactions.executeWithoutResult(tx -> confirmCaptured(orderId, payment));
                return new PaymentStatus(orderId, "SUCCESS", order.getTotalAmount(), "Payment was captured and confirmed; the checkout was not cancelled.");
            }
        }
        boolean allAttemptsFailed = !payments.isEmpty() && payments.stream().allMatch(p -> "failed".equalsIgnoreCase(p.status()));
        if (!payments.isEmpty() && !allAttemptsFailed)
            return status(order, "A payment is still processing. DigiCart will not cancel or release stock until the provider confirms its result.");
        transactions.executeWithoutResult(tx -> releaseCheckout(orderId, "CANCELLED"));
        return new PaymentStatus(orderId, "CANCELLED", order.getTotalAmount(), "Checkout cancelled. Your cart is unchanged and you can start a fresh checkout.");
    }

    protected void confirmCaptured(long orderId, RazorpayGateway.ProviderPayment payment) {
        PurchaseOrder order = orders.findByIdForUpdate(orderId).orElseThrow();
        verifyProviderPayment(order, payment);
        if ("SUCCESS".equals(order.getStatus())) return;
        if (!"PENDING".equals(order.getStatus())) throw problem(HttpStatus.CONFLICT, "ORDER_NOT_PENDING", "This checkout is no longer pending.");
        PaymentAttempt attempt = attempts.findForUpdateByOrderId(orderId).orElseThrow();
        List<PurchaseOrderItem> lines = orderItems.findAllByOrder_IdOrderByIdAsc(orderId);
        for (PurchaseOrderItem line : lines) {
            if (line.getProductId() == null) continue;
            cartItems.findByUserProductVariant(order.getUser().getId(), line.getProductId(),line.getVariantId()).ifPresent(item -> {
                if (item.getQuantity() <= line.getQuantity()) cartItems.delete(item);
                else item.setQuantity(item.getQuantity() - line.getQuantity());
            });
        }
        order.markSuccess(payment.id(), LocalDateTime.now());
        attempt.markSuccess(payment.id());
        if(promotions!=null)promotions.markRedeemed(orderId);
    }

    protected void releaseCheckout(long orderId, String terminalStatus) {
        PurchaseOrder order = orders.findByIdForUpdate(orderId).orElseThrow();
        if (!"PENDING".equals(order.getStatus()) || !order.isInventoryReservationActive()) return;
        for (PurchaseOrderItem line : orderItems.findAllByOrder_IdOrderByIdAsc(orderId)) {
            if (line.getProductId() != null) products.releaseStock(line.getProductId(), line.getQuantity());
            if (line.getVariantId() != null) variants.releaseStock(line.getVariantId(),line.getQuantity());
        }
        order.releaseInventory();
        order.markTerminal(terminalStatus);
        if(promotions!=null)promotions.release(orderId);
        attempts.findForUpdateByOrderId(orderId).ifPresent(a -> a.markTerminal(terminalStatus));
    }

    private void attachOrderTx(long orderId, String providerOrderId) {
        transactions.executeWithoutResult(tx -> attachOrder(orderId, providerOrderId));
    }
    private void markReconciliationTx(long orderId) {
        transactions.executeWithoutResult(tx -> markReconciliation(orderId));
    }

    private void verifyProviderPayment(PurchaseOrder order, RazorpayGateway.ProviderPayment payment) {
        if (payment == null || !order.getRazorpayOrderId().equals(payment.orderId()) || payment.amountPaise() != paise(order.getTotalAmount()) || !"INR".equals(payment.currency())) throw problem(HttpStatus.CONFLICT, "PAYMENT_DETAILS_MISMATCH", "The payment details did not match this checkout.");
    }

    private Prepared snapshot(PurchaseOrder o, PaymentAttempt a, UserAccount u, boolean existing) {
        List<CheckoutItem> lines = orderItems.findAllByOrder_IdOrderByIdAsc(o.getId()).stream()
                .map(i -> new CheckoutItem(i.getProductId() == null ? 0 : i.getProductId(), i.getProductName(),i.getVariantLabel(), i.getProductImageUrl(), i.getQuantity(), i.getUnitPrice(), i.getLineTotal())).toList();
        return new Prepared(o.getId(), o.getRazorpayOrderId(), a.getProviderOrderId(), paise(o.getTotalAmount()), o.getSubtotal(), o.getShippingAmount(), o.getPlatformFee(), o.getGstAmount(),o.getCouponCode(),o.getDiscountAmount(), o.getTotalAmount(), lines, u.getFirstName()+" "+u.getLastName(), u.getEmail(), u.getPhoneNumber(), o.getDeliveryRecipientName(), o.getDeliveryPhoneNumber(), o.getDeliveryAddressLine1(), o.getDeliveryAddressLine2(), o.getDeliveryCity(), o.getDeliveryState(), o.getDeliveryPostalCode(), o.getDeliveryCountry(), existing);
    }

    private CheckoutResponse response(Prepared p, String providerOrderId, String keyId) {
        return new CheckoutResponse(p.orderId(), providerOrderId, p.amountPaise(), "INR", keyId, p.subtotal(), p.shipping(), p.platform(), p.gst(),p.couponCode(),p.discountAmount(), p.total(), p.items(), p.customerName(), p.email(), p.phone(), "PENDING", p.deliveryRecipientName(), p.deliveryPhoneNumber(), p.deliveryAddressLine1(), p.deliveryAddressLine2(), p.deliveryCity(), p.deliveryState(), p.deliveryPostalCode(), p.deliveryCountry());
    }
    private static long paise(BigDecimal amount) { return amount.movePointRight(2).longValueExact(); }
    private static String receipt(long id) { return "digicart-" + id; }
    private PaymentStatus status(PurchaseOrder order, String message) { return new PaymentStatus(order.getId(), order.getStatus(), order.getTotalAmount(), message); }
    private static PaymentProblem problem(HttpStatus status, String code, String message) { return new PaymentProblem(status, code, message); }
    private record Prepared(long orderId, String razorpayOrderId, String providerOrderId, long amountPaise,
            BigDecimal subtotal, BigDecimal shipping, BigDecimal platform, BigDecimal gst,String couponCode,BigDecimal discountAmount, BigDecimal total,
            List<CheckoutItem> items, String customerName, String email, String phone, String deliveryRecipientName,
            String deliveryPhoneNumber, String deliveryAddressLine1, String deliveryAddressLine2, String deliveryCity,
            String deliveryState, String deliveryPostalCode, String deliveryCountry, boolean existing) { }
}
