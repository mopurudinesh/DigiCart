package com.digicart.cart.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.auth.model.UserAccount;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.cart.dto.CartItemResponse;
import com.digicart.cart.dto.CartResponse;
import com.digicart.cart.entity.CartItem;
import com.digicart.cart.repository.CartItemRepository;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.ProductImageRepository.ProductImageRow;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.product.repository.ProductVariantRepository;
import com.digicart.catalog.product.entity.ProductVariant;
import com.digicart.catalog.product.util.ProductOptionsJson;

@Service
public class CartService {
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private final CartItemRepository cartItems;
    private final UserAccountRepository users;
    private final ProductRepository products;
    private final ProductImageRepository images;
    private final ProductVariantRepository variants;
    private final BigDecimal shippingFee;
    private final BigDecimal platformFee;
    private final BigDecimal gstRate;

    public CartService(CartItemRepository cartItems, UserAccountRepository users,
            ProductRepository products, ProductImageRepository images, ProductVariantRepository variants,
            @Value("${digicart.shipping.fee:0.00}") BigDecimal shippingFee,
            @Value("${digicart.platform.fee:5.00}") BigDecimal platformFee,
            @Value("${digicart.tax.gst-rate:0.008}") BigDecimal gstRate) {
        this.cartItems = cartItems;
        this.users = users;
        this.products = products;
        this.images = images;
        this.variants=variants;
        this.shippingFee = shippingFee;
        this.platformFee = platformFee;
        this.gstRate = gstRate;
    }

    @Transactional
    public CartResponse add(long userId, long productId, Long variantId) {
        return add(userId,productId,variantId,1);
    }

    @Transactional
    public CartResponse add(long userId, long productId, Long variantId, int quantity) {
        if(quantity<1||quantity>100) throw new CartProblem(HttpStatus.BAD_REQUEST,"INVALID_QUANTITY","Choose a quantity between 1 and 100.");
        UserAccount user = lockUser(userId);
        Product product = availableProduct(productId);
        CartItem item = cartItems.findByUserProductVariant(userId, productId,variantId).orElse(null);
        ProductVariant variant=selectedVariant(productId,variantId);
        int nextQuantity = item == null ? quantity : item.getQuantity() + quantity;
        checkStock(product,variant,nextQuantity);
        if (item == null) cartItems.save(new CartItem(user, product, variant, nextQuantity));
        else item.setQuantity(nextQuantity);
        return get(userId);
    }
    @Transactional public CartResponse add(long userId,long productId){return add(userId,productId,null);}

    @Transactional(readOnly = true)
    public CartResponse get(long userId) {
        List<CartItem> items = cartItems.findAllByUser_IdOrderByCreatedAtAscIdAsc(userId);
        List<Long> productIds = items.stream().map(item -> item.getProduct().getId()).toList();
        Map<Long, String> imageByProduct = new HashMap<>();
        if (!productIds.isEmpty()) {
            for (ProductImageRow image : images.findCatalogImageUrls(productIds)) {
                imageByProduct.putIfAbsent(image.getProductId(), image.getImageUrl());
            }
        }

        BigDecimal subtotal = ZERO;
        int itemCount = 0;
        for (CartItem item : items) {
            subtotal = subtotal.add(unitPrice(item).multiply(BigDecimal.valueOf(item.getQuantity())));
            itemCount += item.getQuantity();
        }
        boolean empty = items.isEmpty();
        BigDecimal shipping = empty ? ZERO : shippingFee;
        BigDecimal platform = empty ? ZERO : platformFee;
        BigDecimal gst = empty ? ZERO : subtotal.multiply(gstRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(shipping).add(platform).add(gst);
        List<CartItemResponse> responseItems = items.stream().map(item -> {
            Product product = item.getProduct();
            ProductVariant variant=item.getVariant();
            BigDecimal price=unitPrice(item);
            BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
            return new CartItemResponse(product.getId(), product.getName(), product.getCategory().getName(),
                    variant!=null&&variant.getImageUrl()!=null?variant.getImageUrl():imageByProduct.get(product.getId()),
                    price, item.getQuantity(), lineTotal, variant==null?product.getStock():variant.getStock(),
                    variant==null?null:variant.getId(),variant==null?null:variant.getDisplayLabel(),
                    variant==null?Map.of():readOptions(variant),variant==null?null:variant.getDescription());
        }).toList();
        return new CartResponse(responseItems, subtotal, shipping, platform, gst, itemCount, total);
    }

    @Transactional
    public CartResponse update(long userId, long productId, Long variantId, int quantity) {
        lockUser(userId);
        CartItem item = cartItems.findByUserProductVariant(userId, productId,variantId)
                .orElseThrow(() -> new CartProblem(HttpStatus.NOT_FOUND, "CART_ITEM_NOT_FOUND",
                        "This product is not in your cart."));
        if (quantity == 0) cartItems.delete(item);
        else {
            Product product = availableProduct(productId);
            ProductVariant variant=selectedVariant(productId,variantId);
            checkStock(product,variant,quantity);
            item.setQuantity(quantity);
        }
        return get(userId);
    }
    @Transactional public CartResponse update(long userId,long productId,int quantity){return update(userId,productId,null,quantity);}

    @Transactional
    public CartResponse remove(long userId, long productId, Long variantId) {
        lockUser(userId);
        cartItems.findByUserProductVariant(userId, productId,variantId).ifPresent(cartItems::delete);
        return get(userId);
    }
    @Transactional public CartResponse remove(long userId,long productId){return remove(userId,productId,null);}

    @Transactional(readOnly = true)
    public long count(long userId) {
        return cartItems.countUnitsByUserId(userId);
    }

    private UserAccount lockUser(long userId) {
        return users.findByIdForCartUpdate(userId).orElseThrow(() -> new CartProblem(HttpStatus.NOT_FOUND,
                "CUSTOMER_NOT_FOUND", "The customer account could not be found."));
    }

    private Product availableProduct(long productId) {
        Product product = products.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new CartProblem(HttpStatus.NOT_FOUND, "PRODUCT_UNAVAILABLE",
                        "This product is no longer available."));
        if (!product.getCategory().isActive()) {
            throw new CartProblem(HttpStatus.NOT_FOUND, "PRODUCT_UNAVAILABLE", "This product is no longer available.");
        }
        return product;
    }

    private ProductVariant selectedVariant(long productId,Long variantId) {
        List<ProductVariant> available=variants.findAllByProduct_IdAndActiveTrueOrderByIdAsc(productId);
        if (available.isEmpty() && variantId==null) return null;
        if (variantId==null) throw new CartProblem(HttpStatus.BAD_REQUEST,"PRODUCT_OPTION_REQUIRED","Choose the available product options before adding it to your cart.");
        return variants.findByIdAndProduct_IdAndActiveTrue(variantId,productId).orElseThrow(() ->
                new CartProblem(HttpStatus.BAD_REQUEST,"INVALID_PRODUCT_OPTION","Choose a valid, available product option."));
    }

    private void checkStock(Product product,ProductVariant variant,int quantity) {
        int available=variant==null?product.getStock():variant.getStock();
        if (available < quantity) {
            throw new CartProblem(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK",
                    available == 0 ? "This product option is out of stock."
                            : "Only " + available + " of this product option are available.");
        }
    }

    private BigDecimal unitPrice(CartItem item) { return item.getVariant()!=null&&item.getVariant().getPrice()!=null?item.getVariant().getPrice():item.getProduct().getPrice(); }
    private Map<String,String> readOptions(ProductVariant variant) {
        try { return ProductOptionsJson.read(variant.getOptionValues()); }
        catch (Exception ex) { return Map.of(); }
    }

    public static class CartProblem extends RuntimeException {
        private final HttpStatus status;
        private final String code;

        public CartProblem(HttpStatus status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }

        public HttpStatus getStatus() { return status; }
        public String getCode() { return code; }
    }
}
