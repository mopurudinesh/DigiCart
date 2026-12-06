package com.digicart.account.service;

import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.digicart.account.dto.AccountDtos.AddressRequest;
import com.digicart.account.dto.AccountDtos.AddressResponse;
import com.digicart.account.model.CustomerAddress;
import com.digicart.account.model.CustomerWishlistItem;
import com.digicart.account.repository.CustomerAddressRepository;
import com.digicart.account.repository.CustomerWishlistRepository;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.catalog.product.dto.CatalogProductResponse;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.product.service.ProductCatalogService;
import com.google.i18n.phonenumbers.PhoneNumberUtil;

@Service
@Transactional
public class CustomerAccountService {
    private final CustomerAddressRepository addresses;
    private final CustomerWishlistRepository wishlist;
    private final UserAccountRepository users;
    private final ProductRepository products;
    private final ProductCatalogService catalog;

    public CustomerAccountService(CustomerAddressRepository addresses, CustomerWishlistRepository wishlist,
            UserAccountRepository users, ProductRepository products, ProductCatalogService catalog) {
        this.addresses=addresses; this.wishlist=wishlist; this.users=users; this.products=products; this.catalog=catalog;
    }

    @Transactional(readOnly=true)
    public List<AddressResponse> getAddresses(long userId) {
        return addresses.findAllByUser_IdOrderByDefaultAddressDescIdDesc(userId).stream().map(this::toResponse).toList();
    }

    public AddressResponse addAddress(long userId, AddressRequest request) {
        UserAccount user = requireUser(userId);
        boolean makeDefault = !addresses.existsByUser_Id(userId);
        if (makeDefault) addresses.clearDefaults(userId);
        CustomerAddress address = addresses.save(new CustomerAddress(user, clean(request.label()), clean(request.recipientName()),
                normalizePhone(request.phoneNumber()), clean(request.addressLine1()), cleanOptional(request.addressLine2()),
                clean(request.city()), clean(request.state()), clean(request.postalCode()), clean(request.country()), makeDefault));
        return toResponse(address);
    }

    public AddressResponse updateAddress(long userId, long addressId, AddressRequest request) {
        CustomerAddress address = requireAddress(userId, addressId);
        address.update(clean(request.label()), clean(request.recipientName()), normalizePhone(request.phoneNumber()),
                clean(request.addressLine1()), cleanOptional(request.addressLine2()), clean(request.city()),
                clean(request.state()), clean(request.postalCode()), clean(request.country()));
        return toResponse(addresses.save(address));
    }

    public AddressResponse setDefaultAddress(long userId, long addressId) {
        CustomerAddress address = requireAddress(userId, addressId);
        addresses.clearDefaults(userId);
        address.setDefaultAddress(true);
        return toResponse(addresses.save(address));
    }

    public void deleteAddress(long userId, long addressId) {
        CustomerAddress address = requireAddress(userId, addressId);
        boolean wasDefault = address.isDefaultAddress();
        addresses.delete(address);
        if (wasDefault) addresses.findFirstByUser_IdOrderByIdAsc(userId).ifPresent(next -> {
            addresses.clearDefaults(userId);
            next.setDefaultAddress(true);
            addresses.save(next);
        });
    }

    @Transactional(readOnly=true)
    public List<CatalogProductResponse> getWishlist(long userId) {
        List<Long> ids = wishlist.findAllByUser_IdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(item -> item.getProduct().getId()).toList();
        return catalog.getActiveProductsByIds(ids);
    }

    public void addWishlistItem(long userId, long productId) {
        UserAccount user = requireUser(userId);
        if (wishlist.findByUser_IdAndProduct_Id(userId, productId).isPresent()) return;
        var product = products.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
        wishlist.save(new CustomerWishlistItem(user, product));
    }

    public void removeWishlistItem(long userId, long productId) {
        wishlist.findByUser_IdAndProduct_Id(userId, productId).ifPresent(wishlist::delete);
    }

    private UserAccount requireUser(long userId) {
        return users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer account not found."));
    }
    private CustomerAddress requireAddress(long userId, long addressId) {
        return addresses.findByIdAndUser_Id(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved address not found."));
    }
    private AddressResponse toResponse(CustomerAddress a) {
        return new AddressResponse(a.getId(), a.getLabel(), a.getRecipientName(), a.getPhoneNumber(),
                a.getAddressLine1(), a.getAddressLine2(), a.getCity(), a.getState(), a.getPostalCode(),
                a.getCountry(), a.isDefaultAddress());
    }
    private static String clean(String value) { return value.trim(); }
    private static String cleanOptional(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private static String normalizePhone(String value) {
        try {
            var util = PhoneNumberUtil.getInstance();
            var parsed = util.parse(value, "IN");
            if (!util.isValidNumber(parsed)) throw new IllegalArgumentException("Enter a valid phone number.");
            return util.format(parsed, PhoneNumberUtil.PhoneNumberFormat.E164);
        } catch (com.google.i18n.phonenumbers.NumberParseException exception) {
            throw new IllegalArgumentException("Enter a valid phone number.");
        }
    }
}
