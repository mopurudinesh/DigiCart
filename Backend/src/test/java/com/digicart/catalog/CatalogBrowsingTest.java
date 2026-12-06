package com.digicart.catalog;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.digicart.catalog.category.entity.Category;
import com.digicart.catalog.category.repository.CategoryRepository;
import com.digicart.cart.repository.CartItemRepository;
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
class CatalogBrowsingTest {
    @Autowired WebApplicationContext context;
    @Autowired CategoryRepository categories;
    @Autowired CartItemRepository cartItems;
    @Autowired ProductRepository products;
    @Autowired ProductVariantRepository variants;
    @Autowired ProductReviewRepository reviews;
    @Autowired ProductImageRepository images;
    @Autowired PurchaseOrderRepository orders;
    @Autowired PurchaseOrderItemRepository orderItems;
    @Autowired PaymentAttemptRepository attempts;
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
        images.deleteAll();
        cartItems.deleteAll();
        attempts.deleteAll();
        orderItems.deleteAll();
        orders.deleteAll();
        reviews.deleteAll();
        variants.deleteAll();
        products.deleteAll();
        categories.deleteAll();
    }

    @Test
    void categoriesArePublicAndOnlyReturnActiveRowsInStableOrder() throws Exception {
        categories.save(new Category("Zulu", "Last", true));
        categories.save(new Category("Alpha", "First", true));
        categories.save(new Category("Hidden", "Inactive", false));

        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alpha"))
                .andExpect(jsonPath("$[1].name").value("Zulu"))
                .andExpect(jsonPath("$[2]").doesNotExist());
    }

    @Test
    void productsFilterPaginateSortAndReturnOrderedImagesWithoutEntityLinks() throws Exception {
        Category audio = categories.save(new Category("Audio", null, true));
        Category phones = categories.save(new Category("Phones", null, true));
        Category hidden = categories.save(new Category("Hidden", null, false));
        Product headphones = products.save(new Product(audio, "Headphones", "Wireless headphones",
                new BigDecimal("69.00"), 4, true));
        products.save(new Product(audio, "Speaker", "Compact speaker", new BigDecimal("39.00"), 0, true));
        products.save(new Product(phones, "Phone", "Smartphone", new BigDecimal("399.00"), 10, true));
        products.save(new Product(hidden, "Secret", "Inactive category product", new BigDecimal("9.00"), 5, true));
        products.save(new Product(audio, "Disabled", "Inactive product", new BigDecimal("8.00"), 5, false));
        images.save(new ProductImage(headphones, "https://images.example.test/headphones-2.jpg", 2, "Side view"));
        images.save(new ProductImage(headphones, "https://images.example.test/headphones-1.jpg", 1, "Front view"));

        mvc.perform(get("/api/products").param("category", " audio ").param("page", "0").param("size", "1")
                        .param("sort", "price-asc").with(user("customer").roles("CUSTOMER"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Speaker"))
                .andExpect(jsonPath("$.items[0].categoryName").value("Audio"))
                .andExpect(jsonPath("$.items[0].stockAvailable").value(false))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items[0].category").doesNotExist());

        mvc.perform(get("/api/products").param("category", "Audio").with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("Headphones"))
                .andExpect(jsonPath("$.items[0].imageUrls[0]").value("https://images.example.test/headphones-1.jpg"))
                .andExpect(jsonPath("$.items[0].imageUrls[1]").value("https://images.example.test/headphones-2.jpg"))
                .andExpect(jsonPath("$.items[0].stockAvailable").value(true));
    }

    @Test
    void invalidProductPaginationIsRejected() throws Exception {
        mvc.perform(get("/api/products").param("size", "49").with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products").param("sort", "price-from-low-to-high")
                        .with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void productDetailsReturnAdminConfiguredActiveOptionsWithTheirOverrides() throws Exception {
        Category footwear=categories.save(new Category("Footwear",null,true));
        Product boot=products.save(new Product(footwear,"Trail Boot","Base description",new BigDecimal("100.00"),2,true));
        ProductVariant blackUk8=variants.save(new ProductVariant(boot,"a".repeat(64),"Size: UK 8 · Colour: Black",
                "{\"Size\":\"UK 8\",\"Colour\":\"Black\"}","Black leather upper",new BigDecimal("125.00"),2,
                "https://images.example.test/black-boot.jpg"));

        mvc.perform(get("/api/products/"+boot.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variants.length()").value(1))
                .andExpect(jsonPath("$.variants[0].id").value(blackUk8.getId()))
                .andExpect(jsonPath("$.variants[0].options.Size").value("UK 8"))
                .andExpect(jsonPath("$.variants[0].options.Colour").value("Black"))
                .andExpect(jsonPath("$.variants[0].price").value(125.00))
                .andExpect(jsonPath("$.variants[0].description").value("Black leather upper"))
                .andExpect(jsonPath("$.variants[0].imageUrl").value("https://images.example.test/black-boot.jpg"));
    }

    @Test
    void categoriesExposeSubcategoriesAndParentFilterIncludesTheirProducts() throws Exception {
        Category fashion = categories.save(new Category("Men's Fashion", "Clothing and accessories", true));
        Category clothing = categories.save(new Category("Men's Clothing", "Everyday clothing", true, fashion, 1));
        products.save(new Product(clothing, "Cotton shirt", "Everyday cotton shirt", new BigDecimal("29.00"), 3, true));

        mvc.perform(get("/api/categories").with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Men's Fashion"))
                .andExpect(jsonPath("$[0].children[0].name").value("Men's Clothing"))
                .andExpect(jsonPath("$[0].children[0].parentId").value(fashion.getId()));

        mvc.perform(get("/api/products").param("category", "Men's Fashion")
                        .with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Cotton shirt"));
    }
}
