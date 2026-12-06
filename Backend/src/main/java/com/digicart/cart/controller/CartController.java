package com.digicart.cart.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.cart.dto.CartAddRequest;
import com.digicart.cart.dto.CartCountResponse;
import com.digicart.cart.dto.CartResponse;
import com.digicart.cart.dto.CartUpdateRequest;
import com.digicart.cart.service.CartService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
@PreAuthorize("hasRole('CUSTOMER')")
@Validated
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CartController {
    private final CartService cart;

    public CartController(CartService cart) { this.cart = cart; }

    @PostMapping("/add")
    public CartResponse add(@AuthenticationPrincipal AuthenticatedUser customer,
            @Valid @RequestBody CartAddRequest request) {
        return cart.add(customer.id(), request.productId(), request.variantId(),
                request.quantity() == null ? 1 : request.quantity());
    }

    @GetMapping
    public CartResponse get(@AuthenticationPrincipal AuthenticatedUser customer) {
        return cart.get(customer.id());
    }

    @GetMapping("/count")
    public CartCountResponse count(@AuthenticationPrincipal AuthenticatedUser customer) {
        return new CartCountResponse(cart.count(customer.id()));
    }

    @PutMapping("/update")
    public CartResponse update(@AuthenticationPrincipal AuthenticatedUser customer,
            @Valid @RequestBody CartUpdateRequest request) {
        return cart.update(customer.id(), request.productId(), request.variantId(), request.quantity());
    }

    @DeleteMapping("/remove")
    public CartResponse remove(@AuthenticationPrincipal AuthenticatedUser customer,
            @RequestParam @jakarta.validation.constraints.Positive long productId,
            @RequestParam(required=false) @jakarta.validation.constraints.Positive Long variantId) {
        return cart.remove(customer.id(), productId, variantId);
    }
}
