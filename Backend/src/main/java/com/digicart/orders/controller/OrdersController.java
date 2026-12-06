package com.digicart.orders.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.orders.dto.OrderDtos.OrderPageResponse;
import com.digicart.orders.dto.OrderDtos.OrderResponse;
import com.digicart.orders.service.OrdersService;

@RestController
@RequestMapping("/api/orders")
@PreAuthorize("hasRole('CUSTOMER')")
public class OrdersController {
    private final OrdersService orders;

    public OrdersController(OrdersService orders) { this.orders = orders; }

    @GetMapping
    public OrderPageResponse list(@AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orders.findCustomerOrders(user.id(), page, size);
    }

    @GetMapping("/{orderId}")
    public OrderResponse detail(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable long orderId) {
        return orders.findCustomerOrder(user.id(), orderId);
    }
}
