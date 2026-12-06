package com.digicart.orders.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.orders.dto.OrderDtos.OrderItemResponse;
import com.digicart.orders.dto.OrderDtos.OrderPageResponse;
import com.digicart.orders.dto.OrderDtos.OrderResponse;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.model.PurchaseOrderItem;
import com.digicart.payment.repository.PurchaseOrderItemRepository;
import com.digicart.payment.repository.PurchaseOrderRepository;

@Service
@Transactional(readOnly = true)
public class OrdersService {
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private final PurchaseOrderRepository orders;
    private final PurchaseOrderItemRepository orderItems;

    public OrdersService(PurchaseOrderRepository orders, PurchaseOrderItemRepository orderItems) {
        this.orders = orders;
        this.orderItems = orderItems;
    }

    public OrderPageResponse findCustomerOrders(long userId, int page, int size) {
        if (page < 0) {
            throw problem(HttpStatus.BAD_REQUEST, "INVALID_PAGE", "Page must be zero or greater.");
        }
        int pageSize = size == 0 ? DEFAULT_PAGE_SIZE : size;
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw problem(HttpStatus.BAD_REQUEST, "INVALID_PAGE_SIZE", "Page size must be between 1 and 50.");
        }

        Page<PurchaseOrder> result = orders.findByUser_IdAndStatusOrderByPaidAtDescIdDesc(
                userId, "SUCCESS", PageRequest.of(page, pageSize));
        List<PurchaseOrder> pageOrders = result.getContent();
        if (pageOrders.isEmpty()) {
            return new OrderPageResponse(List.of(), page, pageSize, result.getTotalElements(),
                    result.getTotalPages(), result.hasNext());
        }

        List<Long> orderIds = pageOrders.stream().map(PurchaseOrder::getId).toList();
        Map<Long, List<PurchaseOrderItem>> linesByOrder = new LinkedHashMap<>();
        for (Long orderId : orderIds) linesByOrder.put(orderId, new ArrayList<>());
        for (PurchaseOrderItem line : orderItems.findAllByOrderIds(orderIds)) {
            linesByOrder.get(line.getOrder().getId()).add(line);
        }

        List<OrderResponse> summaries = pageOrders.stream()
                .map(order -> toResponse(order, linesByOrder.getOrDefault(order.getId(), List.of())))
                .toList();
        return new OrderPageResponse(summaries, page, pageSize, result.getTotalElements(),
                result.getTotalPages(), result.hasNext());
    }

    public OrderResponse findCustomerOrder(long userId, long orderId) {
        PurchaseOrder order = orders.findByIdAndUser_IdAndStatus(orderId, userId, "SUCCESS")
                .orElseThrow(() -> problem(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Order not found."));
        return toResponse(order, orderItems.findAllByOrder_IdOrderByIdAsc(orderId));
    }

    private OrderResponse toResponse(PurchaseOrder order, List<PurchaseOrderItem> lines) {
        List<OrderItemResponse> items = lines.stream().map(line -> new OrderItemResponse(
                line.getId(), line.getProductName(), line.getVariantLabel(), line.getProductDescription(),
                line.getProductImageUrl(), line.getCategoryName(), line.getQuantity(),
                line.getUnitPrice(), line.getLineTotal())).toList();
        int itemCount = lines.stream().mapToInt(PurchaseOrderItem::getQuantity).sum();
        return new OrderResponse(order.getId(), order.getStatus(), order.getCreatedAt(), order.getPaidAt(),
                order.getCurrency(), order.getSubtotal(), order.getShippingAmount(), order.getPlatformFee(),
                order.getGstAmount(), order.getTotalAmount(), itemCount, items, order.getDeliveryRecipientName(),
                order.getDeliveryPhoneNumber(), order.getDeliveryAddressLine1(), order.getDeliveryAddressLine2(),
                order.getDeliveryCity(), order.getDeliveryState(), order.getDeliveryPostalCode(), order.getDeliveryCountry());
    }

    private static OrdersProblem problem(HttpStatus status, String code, String message) {
        return new OrdersProblem(status, code, message);
    }
}
