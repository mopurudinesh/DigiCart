package com.digicart.admin;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import jakarta.servlet.http.Cookie;

import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.catalog.category.entity.Category;
import com.digicart.catalog.category.repository.CategoryRepository;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.review.entity.ProductReview;
import com.digicart.catalog.review.repository.ProductReviewRepository;

@SpringBootTest
@ActiveProfiles("test")
class AdminAccessTest {
    @Autowired WebApplicationContext context;
    @Autowired UserAccountRepository users;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired ProductReviewRepository reviews;
    @Autowired PasswordEncoder passwords;
    MockMvc mvc;
    String email;
    String password="A-secure-admin-password-42!";

    @BeforeEach void setup() {
        mvc=MockMvcBuilders.webAppContextSetup(context).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        email="admin-"+UUID.randomUUID()+"@example.test";
        users.save(new UserAccount("Store","Admin",email,passwords.encode(password),null,UserRole.ADMIN));
    }

    @Test void customerRoleCannotUseAdminLoginOrAdminApis() throws Exception {
        String customerEmail="customer-"+UUID.randomUUID()+"@example.test";
        users.save(new UserAccount("Store","Customer",customerEmail,passwords.encode(password),null,UserRole.CUSTOMER));
        mvc.perform(post("/api/auth/admin/login").with(csrfCookie()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\""+customerEmail+"\",\"password\":\""+password+"\"}"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ADMIN_ACCESS_DENIED"));
        mvc.perform(get("/admin/business/overall").with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @Test void administratorLoginAndBusinessReportAreAvailableToAdminOnly() throws Exception {
        mvc.perform(post("/api/auth/admin/login").with(csrfCookie()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\""+email+"\",\"password\":\""+password+"\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(get("/admin/business/overall").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.timezone").value("Asia/Kolkata"))
                .andExpect(jsonPath("$.successfulOrderCount").isNumber());
        mvc.perform(get("/admin/reviews?page=0&size=20").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(20));
        mvc.perform(get("/admin/reviews").with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @Test void administratorCanHideAndRestoreAReview() throws Exception {
        var customer = users.save(new UserAccount("Review", "Customer", "review-"+UUID.randomUUID()+"@example.test",
                passwords.encode(password), null, UserRole.CUSTOMER));
        var category = categories.save(new Category("Review category "+UUID.randomUUID(), "", true));
        var product = products.save(new Product(category, "Review test product", "Description",
                new BigDecimal("25.00"), 5, true));
        var review = reviews.save(new ProductReview(product, customer, 2, "Needs better finishing."));
        var principal = new AuthenticatedUser(users.findByEmailIgnoreCase(email).orElseThrow().getId(),
                "Store", "Admin", email, UserRole.ADMIN, UUID.randomUUID().toString());
        var adminAuth = new UsernamePasswordAuthenticationToken(principal, "",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        mvc.perform(get("/admin/reviews?page=0&size=20").with(authentication(adminAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").value(review.getId()))
                .andExpect(jsonPath("$.items[0].customerName").value("Review Customer"))
                .andExpect(jsonPath("$.items[0].visible").value(true))
                .andExpect(jsonPath("$.items[0].customerEmail").doesNotExist());
        mvc.perform(patch("/admin/reviews/"+review.getId()).with(authentication(adminAuth)).with(csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"visible\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.visible").value(false));
        mvc.perform(patch("/admin/reviews/"+review.getId()).with(authentication(adminAuth)).with(csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"visible\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.visible").value(true));
    }

    private RequestPostProcessor csrfCookie() throws Exception {
        MvcResult result=mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        String token=result.getResponse().getContentAsString().replaceAll(".*\\\"token\\\":\\\"([^\\\"]+)\\\".*", "$1");
        return request -> { request.addHeader("X-XSRF-TOKEN",token); request.setCookies(new Cookie("XSRF-TOKEN",token)); return request; };
    }
}
