package com.digicart.account.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.digicart.account.dto.AccountDtos.AddressRequest;
import com.digicart.account.dto.AccountDtos.AddressResponse;
import com.digicart.account.service.CustomerAccountService;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.catalog.product.dto.CatalogProductResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/account")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerAccountController {
    private final CustomerAccountService account;
    public CustomerAccountController(CustomerAccountService account) { this.account=account; }

    @GetMapping("/addresses")
    public List<AddressResponse> addresses(@AuthenticationPrincipal AuthenticatedUser user) {
        return account.getAddresses(user.id());
    }
    @PostMapping("/addresses") @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse addAddress(@AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AddressRequest request) { return account.addAddress(user.id(), request); }
    @PutMapping("/addresses/{addressId}")
    public AddressResponse updateAddress(@AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive long addressId, @Valid @RequestBody AddressRequest request) {
        return account.updateAddress(user.id(), addressId, request);
    }
    @PutMapping("/addresses/{addressId}/default")
    public AddressResponse setDefault(@AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive long addressId) { return account.setDefaultAddress(user.id(), addressId); }
    @DeleteMapping("/addresses/{addressId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAddress(@AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive long addressId) { account.deleteAddress(user.id(), addressId); }

    @GetMapping("/wishlist")
    public List<CatalogProductResponse> wishlist(@AuthenticationPrincipal AuthenticatedUser user) {
        return account.getWishlist(user.id());
    }
    @PostMapping("/wishlist/{productId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addWishlistItem(@AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive long productId) { account.addWishlistItem(user.id(), productId); }
    @DeleteMapping("/wishlist/{productId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeWishlistItem(@AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive long productId) { account.removeWishlistItem(user.id(), productId); }
}
