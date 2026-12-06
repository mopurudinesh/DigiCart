package com.digicart.catalog;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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
import com.digicart.cart.repository.CartItemRepository;
import com.digicart.catalog.category.entity.Category;
import com.digicart.catalog.category.repository.CategoryRepository;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.entity.ProductImage;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.review.repository.ProductReviewRepository;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.model.PurchaseOrderItem;
import com.digicart.payment.repository.PaymentAttemptRepository;
import com.digicart.payment.repository.PurchaseOrderItemRepository;
import com.digicart.payment.repository.PurchaseOrderRepository;

@SpringBootTest
@ActiveProfiles("test")
class ProductReviewFlowTest {
    @Autowired WebApplicationContext context;
    @Autowired UserAccountRepository users;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired ProductImageRepository images;
    @Autowired ProductReviewRepository reviews;
    @Autowired CartItemRepository carts;
    @Autowired PurchaseOrderRepository orders;
    @Autowired PurchaseOrderItemRepository orderItems;
    @Autowired PaymentAttemptRepository attempts;
    MockMvc mvc;
    UserAccount customer;
    Product product;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        attempts.deleteAll();
        orderItems.deleteAll();
        orders.deleteAll();
        reviews.deleteAll();
        carts.deleteAll();
        images.deleteAll();
        products.deleteAll();
        categories.deleteAll();
        customer = users.save(new UserAccount("Review", "Customer", "review-" + UUID.randomUUID() + "@example.test",
                "test-hash", null, UserRole.CUSTOMER));
        Category footwear = categories.save(new Category("Footwear", "Test collection", true));
        product = products.save(new Product(footwear, "Reviewed sneaker", "Comfortable test shoe",
                new BigDecimal("2499.00"), 4, true));
        images.save(new ProductImage(product, "https://images.example.test/reviewed-sneaker.jpg", 0, "Sneaker"));
    }

    @Test
    void productDetailsAndReviewsArePublicAndNewReviewsUpdateTheRatingSummary() throws Exception {
        mvc.perform(get("/api/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Reviewed sneaker"))
                .andExpect(jsonPath("$.imageUrls[0]").value("https://images.example.test/reviewed-sneaker.jpg"))
                .andExpect(jsonPath("$.averageRating").value(0))
                .andExpect(jsonPath("$.reviewCount").value(0));
        mvc.perform(get("/api/products/{id}/reviews", product.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));
        mvc.perform(get("/api/products/{id}/reviews/mine", product.getId()))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/products/{id}/reviews", product.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":4,\"reviewText\":\"Comfortable fit and good finish.\"}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/products/{id}/reviews", product.getId()).with(customerAuth()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":4,\"reviewText\":\"Comfortable fit and good finish.\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reviewerName").value("Review C."))
                .andExpect(jsonPath("$.mine").value(true));
        mvc.perform(get("/api/products/{id}", product.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.averageRating").value(4))
                .andExpect(jsonPath("$.reviewCount").value(1));
        mvc.perform(get("/api/products/{id}/reviews", product.getId()).with(customerAuth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].mine").value(true));
        mvc.perform(get("/api/products/{id}/reviews", product.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].verifiedPurchase").value(false));

        mvc.perform(post("/api/products/{id}/reviews", product.getId()).with(customerAuth()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5,\"reviewText\":\"Submitting a second review.\"}"))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/products/{id}/reviews/mine", product.getId()).with(customerAuth()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5,\"reviewText\":\"Updated review with an even better fit.\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(5));
        mvc.perform(get("/api/products/{id}", product.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.averageRating").value(5))
                .andExpect(jsonPath("$.reviewCount").value(1));
    }

    @Test
    void onlyACompletedOrderForTheReviewedProductReceivesVerifiedPurchaseBadge() throws Exception {
        mvc.perform(post("/api/products/{id}/reviews", product.getId()).with(customerAuth()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5,\"reviewText\":\"Excellent quality and fit.\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.verifiedPurchase").value(false));

        PurchaseOrder order = new PurchaseOrder(customer, new BigDecimal("2499.00"), BigDecimal.ZERO,
                new BigDecimal("5.00"), new BigDecimal("19.99"), new BigDecimal("2523.99"), LocalDateTime.now());
        orders.saveAndFlush(order);
        order.markSuccess("pay_review_verified", LocalDateTime.now());
        orders.saveAndFlush(order);
        orderItems.saveAndFlush(new PurchaseOrderItem(order, product, null, 1));

        mvc.perform(get("/api/products/{id}/reviews", product.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].verifiedPurchase").value(true));
        mvc.perform(get("/api/products/{id}/reviews/mine", product.getId()).with(customerAuth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.verifiedPurchase").value(true));
    }

    @Test
    void reviewRatingAndTextAreValidated() throws Exception {
        mvc.perform(post("/api/products/{id}/reviews", product.getId()).with(customerAuth()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":6,\"reviewText\":\"Too high\"}"))
                .andExpect(status().isBadRequest());
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor customerAuth() {
        AuthenticatedUser principal = new AuthenticatedUser(customer.getId(), customer.getFirstName(),
                customer.getLastName(), customer.getEmail(), customer.getRole(), "test-jwt-id");
        return authentication(new UsernamePasswordAuthenticationToken(principal, null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))));
    }
}
