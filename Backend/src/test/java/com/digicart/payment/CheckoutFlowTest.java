package com.digicart.payment;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.hamcrest.Matchers.containsString;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.account.model.CustomerAddress;
import com.digicart.account.repository.CustomerAddressRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.cart.entity.CartItem;
import com.digicart.cart.repository.CartItemRepository;
import com.digicart.catalog.category.entity.Category;
import com.digicart.catalog.category.repository.CategoryRepository;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.review.repository.ProductReviewRepository;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.repository.PaymentAttemptRepository;
import com.digicart.payment.repository.PurchaseOrderItemRepository;
import com.digicart.payment.repository.PurchaseOrderRepository;
import com.digicart.payment.service.RazorpayGateway;

@SpringBootTest
@ActiveProfiles("test")
class CheckoutFlowTest {
    @Autowired WebApplicationContext context;
    @Autowired UserAccountRepository users;
    @Autowired CustomerAddressRepository addresses;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired ProductReviewRepository reviews;
    @Autowired CartItemRepository cartItems;
    @Autowired PurchaseOrderRepository orders;
    @Autowired PurchaseOrderItemRepository orderLines;
    @Autowired PaymentAttemptRepository attempts;
    @MockitoBean RazorpayGateway gateway;

    MockMvc mvc;
    UserAccount customer;
    CustomerAddress deliveryAddress;
    Product shoe;
    AtomicReference<String> providerReceipt = new AtomicReference<>();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        attempts.deleteAll(); orderLines.deleteAll(); orders.deleteAll(); reviews.deleteAll(); cartItems.deleteAll(); products.deleteAll(); categories.deleteAll();
        customer = users.save(new UserAccount("Checkout", "Customer", "checkout-" + UUID.randomUUID() + "@example.test", "not-a-real-password-hash", "9876543210", UserRole.CUSTOMER));
        deliveryAddress = addresses.save(new CustomerAddress(customer, "Home", "Checkout Customer", "9876543210",
                "1 Test Street", null, "Kolkata", "West Bengal", "700001", "India", true));
        Category footwear = categories.save(new Category("Footwear", "Checkout collection", true));
        shoe = products.save(new Product(footwear, "Test shoe", "Test description", new BigDecimal("100.00"), 3, true));
        cartItems.save(new CartItem(customer, shoe, 1));
        when(gateway.getPublicKeyId()).thenReturn("rzp_test_public");
        when(gateway.createOrder(anyLong(), anyString())).thenAnswer(call -> {
            providerReceipt.set(call.getArgument(1));
            return new RazorpayGateway.ProviderOrder("order_test_1", call.getArgument(0), "INR", call.getArgument(1), "created");
        });
        when(gateway.fetchOrder("order_test_1")).thenAnswer(call -> new RazorpayGateway.ProviderOrder(
                "order_test_1", 10580, "INR", providerReceipt.get(), "created"));
        when(gateway.verifyCheckoutSignature(anyString(), anyString(), anyString())).thenReturn(true);
        when(gateway.fetchPayment("pay_test_1")).thenReturn(new RazorpayGateway.ProviderPayment(
                "pay_test_1", "order_test_1", 10580, "INR", "captured", true));
    }

    @Test
    void checkoutSnapshotsServerTotalReservesStockAndConsumesCartOnlyAfterCapturedPayment() throws Exception {
        String key = UUID.randomUUID().toString();
        mvc.perform(post("/api/payment/create").param("addressId", deliveryAddress.getId().toString()).with(authentication(customerAuth())).with(csrf())
                        .header("Idempotency-Key", key))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.amountPaise").value(10580))
                .andExpect(jsonPath("$.subtotal").value(100.00)).andExpect(jsonPath("$.gstAmount").value(0.80))
                .andExpect(jsonPath("$.shippingAmount").value(0.00)).andExpect(jsonPath("$.platformFee").value(5.00))
                .andExpect(jsonPath("$.keyId").value("rzp_test_public")).andReturn();

        PurchaseOrder order = orders.findAll().get(0);
        org.junit.jupiter.api.Assertions.assertEquals("order_test_1", order.getRazorpayOrderId());
        org.junit.jupiter.api.Assertions.assertEquals(2, products.findById(shoe.getId()).orElseThrow().getStock());
        org.junit.jupiter.api.Assertions.assertEquals(1, cartItems.findAllByUser_IdOrderByCreatedAtAscIdAsc(customer.getId()).size());

        mvc.perform(post("/api/payment/verify").with(authentication(customerAuth())).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":" + order.getId() + ",\"razorpay_order_id\":\"order_test_1\",\"razorpay_payment_id\":\"pay_test_1\",\"razorpay_signature\":\"signed\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.totalAmount").value(105.80));

        org.junit.jupiter.api.Assertions.assertEquals("SUCCESS", orders.findById(order.getId()).orElseThrow().getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(0L, cartItems.count());
        org.junit.jupiter.api.Assertions.assertEquals(2, products.findById(shoe.getId()).orElseThrow().getStock());
    }

    @Test
    void unauthenticatedCustomerCannotStartPayment() throws Exception {
        mvc.perform(post("/api/payment/create").with(csrf()).header("Idempotency-Key", UUID.randomUUID().toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cancellingUnpaidCheckoutReleasesReservedStockAndKeepsCart() throws Exception {
        mvc.perform(post("/api/payment/create").param("addressId", deliveryAddress.getId().toString()).with(authentication(customerAuth())).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString()))
                .andExpect(status().isCreated());
        PurchaseOrder order = orders.findAll().get(0);
        when(gateway.fetchPaymentsForOrder("order_test_1")).thenReturn(List.of());

        mvc.perform(post("/api/payment/{orderId}/cancel", order.getId())
                        .with(authentication(customerAuth())).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));

        org.junit.jupiter.api.Assertions.assertEquals("CANCELLED", orders.findById(order.getId()).orElseThrow().getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(3, products.findById(shoe.getId()).orElseThrow().getStock());
        org.junit.jupiter.api.Assertions.assertEquals(1L, cartItems.count());
    }

    @Test
    void returningToCartAutomaticallyClosesAnUnpaidCheckout() throws Exception {
        mvc.perform(post("/api/payment/create").param("addressId", deliveryAddress.getId().toString()).with(authentication(customerAuth())).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString()))
                .andExpect(status().isCreated());
        PurchaseOrder order = orders.findAll().get(0);
        when(gateway.fetchPaymentsForOrder("order_test_1")).thenReturn(List.of());

        mvc.perform(post("/api/payment/return").with(authentication(customerAuth())).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].orderId").value(order.getId()))
                .andExpect(jsonPath("$[0].status").value("CANCELLED"));

        org.junit.jupiter.api.Assertions.assertEquals("CANCELLED", orders.findById(order.getId()).orElseThrow().getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(3, products.findById(shoe.getId()).orElseThrow().getStock());
        org.junit.jupiter.api.Assertions.assertEquals(1L, cartItems.count());
    }

    @Test
    void browserCheckoutPreflightAllowsIdempotencyHeader() throws Exception {
        mvc.perform(options("/api/payment/create")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type,idempotency-key,x-xsrf-token"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Headers", containsString("idempotency-key")));
    }

    private UsernamePasswordAuthenticationToken customerAuth() {
        AuthenticatedUser principal = new AuthenticatedUser(customer.getId(), customer.getFirstName(), customer.getLastName(), customer.getEmail(), customer.getRole(), UUID.randomUUID().toString());
        return new UsernamePasswordAuthenticationToken(principal, "", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }
}
