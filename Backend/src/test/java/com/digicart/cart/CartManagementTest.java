package com.digicart.cart;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.cart.entity.CartItem;
import com.digicart.cart.repository.CartItemRepository;
import com.digicart.cart.service.CartService;
import com.digicart.catalog.category.entity.Category;
import com.digicart.catalog.category.repository.CategoryRepository;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.entity.ProductImage;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.product.entity.ProductVariant;
import com.digicart.catalog.product.repository.ProductVariantRepository;
import com.digicart.catalog.review.repository.ProductReviewRepository;
import com.digicart.payment.repository.PaymentAttemptRepository;
import com.digicart.payment.repository.PurchaseOrderItemRepository;
import com.digicart.payment.repository.PurchaseOrderRepository;

@SpringBootTest
@ActiveProfiles("test")
class CartManagementTest {
    @Autowired WebApplicationContext context;
    @Autowired UserAccountRepository users;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired ProductVariantRepository variants;
    @Autowired ProductReviewRepository reviews;
    @Autowired ProductImageRepository images;
    @Autowired CartItemRepository cartItems;
    @Autowired CartService cartService;
    @Autowired PurchaseOrderRepository orders;
    @Autowired PurchaseOrderItemRepository orderItems;
    @Autowired PaymentAttemptRepository attempts;

    MockMvc mvc;
    UserAccount customer;
    Product sneaker;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        images.deleteAll();
        cartItems.deleteAll();
        attempts.deleteAll();
        orderItems.deleteAll();
        orders.deleteAll();
        reviews.deleteAll();
        variants.deleteAll();
        products.deleteAll();
        categories.deleteAll();
        customer = users.save(new UserAccount("Test", "Customer", "cart-" + UUID.randomUUID() + "@example.test", "not-a-real-password-hash",
                null, UserRole.CUSTOMER));
        Category footwear = categories.save(new Category("Footwear", "Test collection", true));
        sneaker = products.save(new Product(footwear, "Test sneaker", "Test product", new BigDecimal("100.00"), 3, true));
        images.save(new ProductImage(sneaker, "https://images.example.test/sneaker.jpg", 0, "Sneaker"));
    }

    @Test
    void cartEndpointsRequireCustomerAuthentication() throws Exception {
        mvc.perform(get("/api/cart")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/cart/add").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":" + sneaker.getId() + "}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addCountViewAndRemoveUseServerCalculatedTotals() throws Exception {
        mvc.perform(post("/api/cart/add").with(customerAuth()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + sneaker.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(1))
                .andExpect(jsonPath("$.items[0].imageUrl").value("https://images.example.test/sneaker.jpg"))
                .andExpect(jsonPath("$.subtotal").value(100.00))
                .andExpect(jsonPath("$.shippingAmount").value(0.00))
                .andExpect(jsonPath("$.platformFee").value(5.00))
                .andExpect(jsonPath("$.gstAmount").value(0.80))
                .andExpect(jsonPath("$.grandTotal").value(105.80));

        mvc.perform(post("/api/cart/add").with(customerAuth()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + sneaker.getId() + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.itemCount").value(2));

        mvc.perform(get("/api/cart/count").with(customerAuth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.count").value(2));

        mvc.perform(delete("/api/cart/remove").param("productId", sneaker.getId().toString())
                        .with(customerAuth()).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.shippingAmount").value(0.00)).andExpect(jsonPath("$.grandTotal").value(0.00));
    }

    @Test
    void quantityChangesCheckStockAndZeroRemovesTheItem() throws Exception {
        cartItems.save(new CartItem(customer, sneaker, 1));

        mvc.perform(put("/api/cart/update").with(customerAuth()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + sneaker.getId() + ",\"quantity\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(3))
                .andExpect(jsonPath("$.gstAmount").value(2.40))
                .andExpect(jsonPath("$.grandTotal").value(307.40));

        mvc.perform(put("/api/cart/update").with(customerAuth()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + sneaker.getId() + ",\"quantity\":4}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));

        mvc.perform(put("/api/cart/update").with(customerAuth()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + sneaker.getId() + ",\"quantity\":0}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void cartRequiresAndPreservesSelectedProductOptionAndItsPrice() throws Exception {
        ProductVariant boot=variants.save(new ProductVariant(sneaker,"b".repeat(64),"Size: UK 9 · Colour: Brown",
                "{\"Size\":\"UK 9\",\"Colour\":\"Brown\"}","Brown leather upper",new BigDecimal("125.00"),2,
                "https://images.example.test/brown-boot.jpg"));

        mvc.perform(post("/api/cart/add").with(customerAuth()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":"+sneaker.getId()+"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("PRODUCT_OPTION_REQUIRED"));

        mvc.perform(post("/api/cart/add").with(customerAuth()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":"+sneaker.getId()+",\"variantId\":"+boot.getId()+"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].variantLabel").value("Size: UK 9 · Colour: Brown"))
                .andExpect(jsonPath("$.items[0].variantOptions.Size").value("UK 9"))
                .andExpect(jsonPath("$.items[0].unitPrice").value(125.00))
                .andExpect(jsonPath("$.items[0].variantDescription").value("Brown leather upper"))
                .andExpect(jsonPath("$.items[0].imageUrl").value("https://images.example.test/brown-boot.jpg"))
                .andExpect(jsonPath("$.gstAmount").value(1.00))
                .andExpect(jsonPath("$.grandTotal").value(131.00));
    }

    @Test
    void customerCannotReadOrChangeAnotherCustomersCart() throws Exception {
        UserAccount other = users.save(new UserAccount("Other", "Customer", "other-cart@example.test",
                "not-a-real-password-hash", null, UserRole.CUSTOMER));
        cartItems.save(new CartItem(customer, sneaker, 1));

        mvc.perform(get("/api/cart").with(authentication(authenticated(other))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));
        mvc.perform(put("/api/cart/update").with(authentication(authenticated(other))).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + sneaker.getId() + ",\"quantity\":2}"))
                .andExpect(status().isNotFound());
        org.junit.jupiter.api.Assertions.assertEquals(1, cartItems.findAllByUser_IdOrderByCreatedAtAscIdAsc(customer.getId()).get(0).getQuantity());
    }

    @Test
    void simultaneousAddsForOneCustomerIncrementOneCartRowWithoutLosingUpdates() throws Exception {
        Product inStock = products.save(new Product(sneaker.getCategory(), "Concurrent sneaker", "Concurrency check",
                new BigDecimal("100.00"), 10, true));
        var executor = Executors.newFixedThreadPool(5);
        try {
            List<CompletableFuture<Void>> additions = java.util.stream.IntStream.range(0, 5)
                    .mapToObj(worker -> CompletableFuture.runAsync(() -> {
                        cartService.add(customer.getId(), inStock.getId());
                        cartService.add(customer.getId(), inStock.getId());
                    }, executor)).toList();
            CompletableFuture.allOf(additions.toArray(CompletableFuture[]::new)).get(15, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        List<CartItem> storedItems = cartItems.findAllByUser_IdOrderByCreatedAtAscIdAsc(customer.getId());
        org.junit.jupiter.api.Assertions.assertEquals(1, storedItems.size());
        org.junit.jupiter.api.Assertions.assertEquals(10, storedItems.get(0).getQuantity());
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor customerAuth() {
        return authentication(authenticated(customer));
    }

    private UsernamePasswordAuthenticationToken authenticated(UserAccount user) {
        AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getFirstName(), user.getLastName(),
                user.getEmail(), user.getRole(), "test-jwt-id");
        return new UsernamePasswordAuthenticationToken(principal, null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }
}
