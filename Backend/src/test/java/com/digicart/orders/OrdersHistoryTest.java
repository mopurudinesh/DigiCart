package com.digicart.orders;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.StoredJwtTokenRepository;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.cart.repository.CartItemRepository;
import com.digicart.catalog.category.entity.Category;
import com.digicart.catalog.category.repository.CategoryRepository;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.review.repository.ProductReviewRepository;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.model.PurchaseOrderItem;
import com.digicart.payment.repository.PaymentAttemptRepository;
import com.digicart.payment.repository.PurchaseOrderItemRepository;
import com.digicart.payment.repository.PurchaseOrderRepository;
import com.digicart.payment.service.RazorpayGateway;

@SpringBootTest
@ActiveProfiles("test")
class OrdersHistoryTest {
    @Autowired WebApplicationContext context;
    @Autowired UserAccountRepository users;
    @Autowired StoredJwtTokenRepository tokens;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired ProductReviewRepository reviews;
    @Autowired CartItemRepository cartItems;
    @Autowired PurchaseOrderRepository orders;
    @Autowired PurchaseOrderItemRepository orderLines;
    @Autowired PaymentAttemptRepository attempts;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean RazorpayGateway gateway;

    MockMvc mvc;
    UserAccount customer;
    UserAccount anotherCustomer;
    Category category;
    Product product;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        attempts.deleteAll(); orderLines.deleteAll(); orders.deleteAll(); reviews.deleteAll(); cartItems.deleteAll();
        tokens.deleteAll(); products.deleteAll(); categories.deleteAll();
        customer = users.save(new UserAccount("Order", "Customer", "orders-" + UUID.randomUUID() + "@example.test",
                "not-a-real-password-hash", "9876543210", UserRole.CUSTOMER));
        anotherCustomer = users.save(new UserAccount("Another", "Customer", "other-orders-" + UUID.randomUUID() + "@example.test",
                "not-a-real-password-hash", "9876543211", UserRole.CUSTOMER));
        category = categories.save(new Category("Historical Footwear", "Saved category", true));
        product = products.save(new Product(category, "Original trail boot", "Original product details",
                new BigDecimal("2499.00"), 4, true));
    }

    @Test
    void listsOnlyCustomersSuccessfulOrdersNewestFirstWithPaginationAndSnapshots() throws Exception {
        LocalDateTime older = LocalDateTime.now().minusDays(2);
        PurchaseOrder earlier = paidOrder(customer, older, "pay_earlier");
        PurchaseOrder newest = paidOrder(customer, older.plusHours(1), "pay_newer");
        PurchaseOrder pending = new PurchaseOrder(customer, new BigDecimal("2499.00"), BigDecimal.ZERO,
                new BigDecimal("5.00"), new BigDecimal("19.99"), new BigDecimal("2523.99"), LocalDateTime.now().plusMinutes(15));
        orders.saveAndFlush(pending);
        paidOrder(anotherCustomer, older.plusHours(2), "pay_other_customer");

        mvc.perform(get("/api/orders").with(authentication(auth(customer))).param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.orders[0].orderId").value(newest.getId()))
                .andExpect(jsonPath("$.orders[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$.orders[0].items[0].productName").value("Original trail boot"))
                .andExpect(jsonPath("$.orders[0].items[0].unitPrice").value(2499.00));

        mvc.perform(get("/api/orders").with(authentication(auth(customer))).param("page", "1").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.orders[0].orderId").value(earlier.getId()))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void detailUsesFrozenPurchaseValuesEvenWhenCatalogProductChanges() throws Exception {
        PurchaseOrder order = paidOrder(customer, LocalDateTime.now(), "pay_snapshot");
        jdbc.update("UPDATE products SET name = ?, description = ?, price = ? WHERE id = ?",
                "Renamed current boot", "Current catalog description", new BigDecimal("7999.00"), product.getId());

        mvc.perform(get("/api/orders/{orderId}", order.getId()).with(authentication(auth(customer))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(order.getId()))
                .andExpect(jsonPath("$.items[0].productName").value("Original trail boot"))
                .andExpect(jsonPath("$.items[0].productDescription").value("Original product details"))
                .andExpect(jsonPath("$.items[0].categoryName").value("Historical Footwear"))
                .andExpect(jsonPath("$.items[0].unitPrice").value(2499.00))
                .andExpect(jsonPath("$.items[0].lineTotal").value(2499.00))
                .andExpect(jsonPath("$.totalAmount").value(2523.99));
    }

    @Test
    void customersCannotReadAnotherCustomersOrUnsuccessfulOrders() throws Exception {
        PurchaseOrder otherOrder = paidOrder(anotherCustomer, LocalDateTime.now(), "pay_private");
        PurchaseOrder pending = new PurchaseOrder(customer, new BigDecimal("2499.00"), BigDecimal.ZERO,
                new BigDecimal("5.00"), new BigDecimal("19.99"), new BigDecimal("2523.99"), LocalDateTime.now().plusMinutes(15));
        orders.saveAndFlush(pending);

        mvc.perform(get("/api/orders/{orderId}", otherOrder.getId()).with(authentication(auth(customer))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
        mvc.perform(get("/api/orders/{orderId}", pending.getId()).with(authentication(auth(customer))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
    }

    @Test
    void orderHistoryRequiresCustomerAuthenticationAndBoundsPageSize() throws Exception {
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/orders").with(authentication(auth(customer))).param("size", "51"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_PAGE_SIZE"));
    }

    private PurchaseOrder paidOrder(UserAccount owner, LocalDateTime paidAt, String paymentId) {
        PurchaseOrder order = new PurchaseOrder(owner, new BigDecimal("2499.00"), BigDecimal.ZERO,
                new BigDecimal("5.00"), new BigDecimal("19.99"), new BigDecimal("2523.99"), paidAt.plusMinutes(15));
        orders.saveAndFlush(order);
        order.markSuccess(paymentId, paidAt);
        orders.saveAndFlush(order);
        orderLines.saveAndFlush(new PurchaseOrderItem(order, product, "https://example.test/original-boot.jpg", 1));
        return order;
    }

    private UsernamePasswordAuthenticationToken auth(UserAccount account) {
        AuthenticatedUser principal = new AuthenticatedUser(account.getId(), account.getFirstName(),
                account.getLastName(), account.getEmail(), account.getRole(), "test-jwt");
        return new UsernamePasswordAuthenticationToken(principal, null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }
}
