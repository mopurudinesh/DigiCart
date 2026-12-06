package com.digicart.admin.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.admin.dto.AdminDtos.*;
import com.digicart.admin.model.AdminOrderEvent;
import com.digicart.admin.model.AdminAuditEvent;
import com.digicart.admin.repository.AdminOrderEventRepository;
import com.digicart.admin.repository.AdminOrderRepository;
import com.digicart.admin.repository.AdminAuditEventRepository;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.repository.PurchaseOrderItemRepository;
import com.digicart.payment.service.CheckoutService;

@Service
public class AdminOrderService {
    private static final Set<String> PAYMENT_STATUSES = Set.of("PENDING", "SUCCESS", "FAILED", "CANCELLED", "EXPIRED");
    private static final Set<String> FULFILLMENT_STATUSES = Set.of("UNFULFILLED", "PROCESSING", "SHIPPED", "DELIVERED");
    private final AdminOrderRepository orders;
    private final PurchaseOrderItemRepository items;
    private final AdminOrderEventRepository events;
    private final UserAccountRepository users;
    private final CheckoutService checkout;
    private final AdminAuditEventRepository audit;

    public AdminOrderService(AdminOrderRepository orders, PurchaseOrderItemRepository items,
            AdminOrderEventRepository events, UserAccountRepository users,CheckoutService checkout,AdminAuditEventRepository audit) {
        this.orders = orders;
        this.items = items;
        this.events = events;
        this.users = users;
        this.checkout=checkout;this.audit=audit;
    }

    public AdminOrderView cancelPendingCheckout(long orderId,AuthenticatedUser principal) {
        PurchaseOrder order=orders.findById(orderId).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"ORDER_NOT_FOUND","Order not found."));
        if(!"PENDING".equals(order.getStatus()))throw new AdminProblem(HttpStatus.CONFLICT,"ORDER_NOT_PENDING","Only a pending payment checkout can be closed here.");
        var result=checkout.cancel(order.getUser().getId(),orderId);
        UserAccount actor=users.findById(principal.id()).orElseThrow(()->new AdminProblem(HttpStatus.UNAUTHORIZED,"ADMIN_ACCOUNT_NOT_FOUND","Administrator account is no longer available."));
        audit.save(new AdminAuditEvent(actor,"ORDER",orderId,"CHECKOUT_RECONCILE_OR_CANCEL","{\"status\":\""+result.status()+"\"}"));
        return get(orderId);
    }

    @Transactional(readOnly = true)
    public PageResult<AdminOrderView> listForCustomer(long userId,int page,int size) {
        UserAccount customer=users.findById(userId).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"CUSTOMER_NOT_FOUND","Customer not found."));
        if(customer.getRole()!=UserRole.CUSTOMER)throw new AdminProblem(HttpStatus.NOT_FOUND,"CUSTOMER_NOT_FOUND","Customer not found.");
        int safePage=Math.max(0,page),safeSize=Math.min(50,Math.max(1,size));
        Page<PurchaseOrder> result=orders.findByUser_IdOrderByCreatedAtDescIdDesc(userId,PageRequest.of(safePage,safeSize));
        List<Long> ids=result.getContent().stream().map(PurchaseOrder::getId).toList();
        var lines=ids.isEmpty()?List.<com.digicart.payment.model.PurchaseOrderItem>of():items.findAllByOrderIds(ids);
        var lineMap=lines.stream().collect(java.util.stream.Collectors.groupingBy(line->line.getOrder().getId()));
        var mapped=result.getContent().stream().map(order->toView(order,lineMap.getOrDefault(order.getId(),List.of()),List.of())).toList();
        return new PageResult<>(mapped,result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PageResult<AdminOrderView> list(int page, int size, String search, String paymentStatus, String fulfillmentStatus) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(100, Math.max(1, size));
        String query = search == null ? "" : search.trim().substring(0, Math.min(100, search.trim().length()));
        String payment = normalizeStatus(paymentStatus, PAYMENT_STATUSES);
        String fulfillment = normalizeStatus(fulfillmentStatus, FULFILLMENT_STATUSES);
        Page<PurchaseOrder> result = orders.search(query, payment, fulfillment,
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))));
        List<Long> ids = result.getContent().stream().map(PurchaseOrder::getId).toList();
        var lines = ids.isEmpty() ? List.<com.digicart.payment.model.PurchaseOrderItem>of() : items.findAllByOrderIds(ids);
        var lineMap = lines.stream().collect(java.util.stream.Collectors.groupingBy(line -> line.getOrder().getId()));
        var mapped = result.getContent().stream().map(order -> toView(order,
                lineMap.getOrDefault(order.getId(), List.of()), List.of())).toList();
        return new PageResult<>(mapped, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public AdminOrderView get(long id) {
        PurchaseOrder order = orders.findById(id).orElseThrow(() -> new AdminProblem(HttpStatus.NOT_FOUND,
                "ORDER_NOT_FOUND", "Order not found."));
        return toView(order, items.findAllByOrder_IdOrderByIdAsc(id), eventViews(id));
    }

    @Transactional
    public AdminOrderView updateFulfillment(long id, FulfillmentStatusRequest request, AuthenticatedUser principal) {
        PurchaseOrder order = orders.findByIdForUpdate(id).orElseThrow(() -> new AdminProblem(HttpStatus.NOT_FOUND,
                "ORDER_NOT_FOUND", "Order not found."));
        if (!"SUCCESS".equals(order.getStatus()))
            throw new AdminProblem(HttpStatus.CONFLICT, "ORDER_NOT_PAID", "Fulfillment can only start after payment is confirmed.");
        String current = order.getFulfillmentStatus();
        String next = request.status().trim().toUpperCase(Locale.ROOT);
        boolean valid = switch (current) {
            case "UNFULFILLED" -> "PROCESSING".equals(next);
            case "PROCESSING" -> "SHIPPED".equals(next);
            case "SHIPPED" -> "DELIVERED".equals(next);
            default -> false;
        };
        if (!valid)
            throw new AdminProblem(HttpStatus.CONFLICT, "INVALID_FULFILLMENT_TRANSITION",
                    "Orders move from unfulfilled to processing, shipped, then delivered.");
        UserAccount actor = users.findById(principal.id()).orElseThrow(() -> new AdminProblem(HttpStatus.UNAUTHORIZED,
                "ADMIN_ACCOUNT_NOT_FOUND", "Administrator account is no longer available."));
        order.updateFulfillmentStatus(next);
        events.save(new AdminOrderEvent(order, actor, current, next,
                request.note() == null || request.note().isBlank() ? null : request.note().trim()));
        return toView(order, items.findAllByOrder_IdOrderByIdAsc(id), eventViews(id));
    }

    private List<OrderEventView> eventViews(long orderId) {
        return events.findByOrder_IdOrderByCreatedAtDesc(orderId).stream()
                .map(event -> new OrderEventView(event.getId(), event.getFromStatus(), event.getToStatus(),
                        event.getNote(), event.getActorName(), event.getCreatedAt())).toList();
    }

    private static AdminOrderView toView(PurchaseOrder order,
            List<com.digicart.payment.model.PurchaseOrderItem> items, List<OrderEventView> history) {
        UserAccount customer = order.getUser();
        String name = (customer.getFirstName() + " " + customer.getLastName()).trim();
        return new AdminOrderView(order.getId(), order.getStatus(), order.getFulfillmentStatus(), order.getRefundStatus(),
                order.getCouponCode(),order.getDiscountAmount(),name,
                customer.getEmail(), customer.getPhoneNumber(), order.getCreatedAt() == null ? null : order.getCreatedAt().toString(),
                order.getPaidAt(), order.getSubtotal(), order.getShippingAmount(), order.getPlatformFee(), order.getGstAmount(),
                order.getTotalAmount(), order.getCurrency(), safeProviderReference(order.getRazorpayOrderId()),
                safeProviderReference(order.getRazorpayPaymentId()), order.getDeliveryRecipientName(), order.getDeliveryPhoneNumber(),
                order.getDeliveryAddressLine1(), order.getDeliveryAddressLine2(), order.getDeliveryCity(), order.getDeliveryState(),
                order.getDeliveryPostalCode(), order.getDeliveryCountry(), items.stream().map(line -> new OrderLineView(line.getId(),
                        line.getProductId(), line.getVariantId(), line.getProductName(), line.getVariantLabel(),
                        line.getProductImageUrl(), line.getQuantity(), line.getUnitPrice(), line.getLineTotal())).toList(), history);
    }

    private static String safeProviderReference(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static String normalizeStatus(String value, Set<String> allowed) {
        if (value == null || value.isBlank()) return "";
        String status = value.trim().toUpperCase(Locale.ROOT);
        if (!allowed.contains(status)) throw new AdminProblem(HttpStatus.BAD_REQUEST, "INVALID_ORDER_FILTER", "Choose a valid order status filter.");
        return status;
    }
}
