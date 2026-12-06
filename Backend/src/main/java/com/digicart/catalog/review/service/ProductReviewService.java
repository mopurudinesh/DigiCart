package com.digicart.catalog.review.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import com.digicart.catalog.product.util.ProductOptionsJson;
import com.digicart.catalog.product.repository.ProductVariantRepository;
import com.digicart.catalog.product.entity.ProductVariant;
import com.digicart.catalog.product.dto.ProductDetailsResponse.ProductVariantResponse;
import com.digicart.catalog.product.util.ProductOptionsJson;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.auth.model.UserAccount;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.catalog.product.dto.ProductDetailsResponse;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.review.dto.ProductReviewResponse;
import com.digicart.catalog.review.dto.ReviewPageResponse;
import com.digicart.catalog.review.dto.ReviewRequest;
import com.digicart.catalog.review.entity.ProductReview;
import com.digicart.catalog.review.repository.ProductReviewRepository;
import com.digicart.catalog.review.repository.ProductReviewRepository.ReviewSummary;
import com.digicart.catalog.service.CatalogProblem;
import com.digicart.payment.repository.PurchaseOrderItemRepository;

@Service
public class ProductReviewService {
    private final ProductRepository products;
    private final ProductImageRepository images;
    private final ProductReviewRepository reviews;
    private final UserAccountRepository users;
    private final PurchaseOrderItemRepository purchasedItems;
    private final ProductVariantRepository variants;

    public ProductReviewService(ProductRepository products, ProductImageRepository images,
            ProductReviewRepository reviews, UserAccountRepository users, PurchaseOrderItemRepository purchasedItems,
            ProductVariantRepository variants) {
        this.products = products;
        this.images = images;
        this.reviews = reviews;
        this.users = users;
        this.purchasedItems = purchasedItems;
        this.variants=variants;
    }

    @Transactional(readOnly = true)
    public ProductDetailsResponse getProduct(long productId) {
        Product product = activeProduct(productId);
        List<String> imageUrls = images.findCatalogImageUrls(List.of(productId)).stream()
                .map(ProductImageRepository.ProductImageRow::getImageUrl).toList();
        ReviewSummary summary = reviews.summarize(productId);
        double average = summary.getAverageRating() == null ? 0.0 : summary.getAverageRating();
        long count = summary.getReviewCount() == null ? 0 : summary.getReviewCount();
        List<ProductVariantResponse> optionList=variants.findAllByProduct_IdAndActiveTrueOrderByIdAsc(productId).stream()
                .map(this::variantResponse).toList();
        return new ProductDetailsResponse(productId, product.getName(), product.getBrand(), product.getDescription(), product.getPrice(), product.getOriginalPrice(),
                product.getCategory().getName(), imageUrls, product.getStock(), product.getStock() > 0,
                average, count,optionList,readAttributes(product), product.getVideoUrl());
    }

    private Map<String,String> readAttributes(Product product) {
        if(product.getAttributeValues()==null||product.getAttributeValues().isBlank()) return Map.of();
        try {
            Map<String,String> values=ProductOptionsJson.read(product.getAttributeValues());
            if(product.getCategory().getAttributeSchema()==null) return values;
            JSONArray schema=new JSONArray(product.getCategory().getAttributeSchema());
            Map<String,String> display=new java.util.LinkedHashMap<>();
            for(int i=0;i<schema.length();i++) {
                JSONObject field=schema.getJSONObject(i);
                String key=field.optString("key"); String value=values.get(key);
                if(value!=null&&!value.isBlank()) {
                    String label=field.optString("label",key); Object unitValue=field.opt("unit");
                    String unit=unitValue==null||unitValue==JSONObject.NULL?"":unitValue.toString();
                    display.put(label,value+(unit.isBlank()?"":" "+unit));
                }
            }
            values.forEach((key,value)->{
                if(value==null||value.isBlank()||display.containsKey(key)) return;
                String label=Arrays.stream(key.split("_"))
                        .filter(part->!part.isBlank())
                        .map(part->part.substring(0,1).toUpperCase(Locale.ROOT)+part.substring(1))
                        .collect(java.util.stream.Collectors.joining(" "));
                display.put(label.isBlank()?key:label,value);
            });
            return display;
        }
        catch(Exception ignored) { return Map.of(); }
    }

    private ProductVariantResponse variantResponse(ProductVariant variant) {
        Map<String,String> options;
        try { options=ProductOptionsJson.read(variant.getOptionValues()); }
        catch(Exception ex) { options=Map.of(); }
        return new ProductVariantResponse(variant.getId(),variant.getDisplayLabel(),options,variant.getDescription(),
                variant.getPrice(),variant.getStock(),variant.getImageUrl());
    }

    @Transactional(readOnly = true)
    public ReviewPageResponse getReviews(long productId, Long customerId, int page, int size) {
        activeProduct(productId);
        if (page < 0) throw new IllegalArgumentException("Page must be zero or greater");
        if (size < 1 || size > 50) throw new IllegalArgumentException("Review page size must be between 1 and 50");
        Page<ProductReview> result = reviews.findByProduct_IdAndVisibleTrue(productId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))));
        ReviewSummary summary = reviews.summarize(productId);
        double average = summary.getAverageRating() == null ? 0.0 : summary.getAverageRating();
        List<Long> customerIds = result.getContent().stream()
                .map(review -> review.getUser().getId()).distinct().toList();
        Set<Long> verifiedPurchasers = verifiedPurchasers(productId, customerIds);
        List<ProductReviewResponse> responses = result.getContent().stream()
                .map(review -> response(review, customerId != null && review.getUser().getId().equals(customerId),
                        verifiedPurchasers.contains(review.getUser().getId())))
                .toList();
        return new ReviewPageResponse(responses, result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), average);
    }

    @Transactional(readOnly = true)
    public Optional<ProductReviewResponse> getMyReview(long productId, long customerId) {
        activeProduct(productId);
        Optional<ProductReview> review = reviews.findByProduct_IdAndUser_IdAndVisibleTrue(productId, customerId);
        Set<Long> verified = review.isEmpty() ? Set.of() : verifiedPurchasers(productId, List.of(customerId));
        return review.map(value -> response(value, true, verified.contains(customerId)));
    }

    @Transactional
    public ProductReviewResponse create(long productId, long customerId, ReviewRequest request) {
        UserAccount customer = lockCustomer(customerId);
        Product product = activeProduct(productId);
        if (reviews.existsByProduct_IdAndUser_Id(productId, customerId)) {
            throw new CatalogProblem(HttpStatus.CONFLICT, "REVIEW_ALREADY_EXISTS",
                    "You have already reviewed this product. You can edit your review instead.");
        }
        ProductReview review = reviews.save(new ProductReview(product, customer, request.rating(), request.reviewText().trim(), mediaUrls(request.mediaUrls())));
        reviews.flush();
        return response(review, true, verifiedPurchasers(productId, List.of(customerId)).contains(customerId));
    }

    @Transactional
    public ProductReviewResponse update(long productId, long customerId, ReviewRequest request) {
        lockCustomer(customerId);
        activeProduct(productId);
        ProductReview review = reviews.findByProduct_IdAndUser_IdAndVisibleTrue(productId, customerId)
                .orElseThrow(() -> new CatalogProblem(HttpStatus.NOT_FOUND, "REVIEW_NOT_FOUND",
                        "You do not have a review for this product yet."));
        review.update(request.rating(), request.reviewText().trim(), mediaUrls(request.mediaUrls()));
        reviews.flush();
        return response(review, true, verifiedPurchasers(productId, List.of(customerId)).contains(customerId));
    }

    private UserAccount lockCustomer(long customerId) {
        return users.findByIdForCartUpdate(customerId)
                .orElseThrow(() -> new CatalogProblem(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND",
                        "The customer account could not be found."));
    }

    private Product activeProduct(long productId) {
        Product product = products.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new CatalogProblem(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND",
                        "This product could not be found."));
        if (!product.getCategory().isActive()) {
            throw new CatalogProblem(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "This product could not be found.");
        }
        return product;
    }

    private Set<Long> verifiedPurchasers(long productId, List<Long> customerIds) {
        if (customerIds.isEmpty()) return Set.of();
        return purchasedItems.findVerifiedPurchaserIds(productId, customerIds).stream().collect(Collectors.toSet());
    }

    private ProductReviewResponse response(ProductReview review, boolean mine, boolean verifiedPurchase) {
        UserAccount user = review.getUser();
        String lastInitial = user.getLastName() == null || user.getLastName().isBlank()
                ? "" : " " + user.getLastName().charAt(0) + ".";
        return new ProductReviewResponse(review.getId(), user.getFirstName() + lastInitial,
                review.getRating(), review.getReviewText(), review.getCreatedAt(), mine, verifiedPurchase, review.getMediaUrls());
    }

    private String mediaUrls(List<String> urls) {
        if (urls == null || urls.isEmpty()) return null;
        if (urls.size() > 4 || urls.stream().anyMatch(url -> url == null || !url.matches("/api/media/[a-f0-9-]+\\.(jpg|png|webp|gif|mp4|webm|mov)")))
            throw new CatalogProblem(HttpStatus.BAD_REQUEST, "INVALID_REVIEW_MEDIA", "Review photos and videos must be uploaded through DigiCart.");
        return String.join("\n", urls);
    }
}
