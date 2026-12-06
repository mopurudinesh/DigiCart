package com.digicart.catalog.product.service;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.catalog.product.dto.CatalogProductResponse;
import com.digicart.catalog.product.dto.ProductPageResponse;
import com.digicart.catalog.product.dto.ProductAttributeFacet;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.ProductImageRepository.ProductImageRow;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.product.repository.ProductSalesRepository;
import com.digicart.catalog.product.repository.ProductVariantRepository;
import com.digicart.catalog.product.entity.ProductVariant;
import com.digicart.catalog.product.util.ProductOptionsJson;
import com.digicart.catalog.review.repository.ProductReviewRepository;
import com.digicart.catalog.review.repository.ProductReviewRepository.ProductRatingRow;
import org.json.JSONArray;

@Service
public class ProductCatalogService {
    private static final int DEFAULT_PAGE_SIZE = 12;
    private static final int MAX_PAGE_SIZE = 48;

    private final ProductRepository products;
    private final ProductImageRepository images;
    private final ProductReviewRepository reviews;
    private final ProductVariantRepository variants;
    private final ProductSalesRepository sales;

    public ProductCatalogService(ProductRepository products, ProductImageRepository images,
            ProductReviewRepository reviews,ProductVariantRepository variants, ProductSalesRepository sales) {
        this.products = products;
        this.images = images;
        this.reviews = reviews;
        this.variants=variants;
        this.sales=sales;
    }

    @Transactional(readOnly = true)
    public List<CatalogProductResponse> getBestSellers(int limit) {
        if (limit < 1 || limit > 48) throw new IllegalArgumentException("Best seller limit must be between 1 and 48");
        return getActiveProductsByIds(sales.bestSellingProductIds(limit));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse getActiveProducts(String category, int page, int size, String sort,
            BigDecimal minPrice, BigDecimal maxPrice, boolean inStock, String search, String brand, boolean offers, Double minRating,
            Integer minDiscount, String optionName, String optionValue,String attributeKey,String attributeValue) {
        if (page < 0) throw new IllegalArgumentException("Page must be zero or greater");
        if (size < 1 || size > MAX_PAGE_SIZE) throw new IllegalArgumentException("Page size must be between 1 and 48");
        if (category != null && category.trim().length() > 100) {
            throw new IllegalArgumentException("Category name must be no longer than 100 characters");
        }

        String categoryFilter = category == null || category.isBlank() ? null : category.trim();
        Pageable pageable = PageRequest.of(page, size, toSort(sort));
        if (minPrice != null && minPrice.signum() < 0 || maxPrice != null && maxPrice.signum() < 0
                || minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Enter a valid price range");
        }
        String query = search == null || search.isBlank() ? null : search.trim();
        if (query != null && query.length() > 100) throw new IllegalArgumentException("Search must be 100 characters or less");
        String brandFilter = brand == null || brand.isBlank() ? null : brand.trim();
        if (brandFilter != null && brandFilter.length() > 100) throw new IllegalArgumentException("Brand must be 100 characters or less");
        if (minRating != null && (minRating < 1 || minRating > 5)) throw new IllegalArgumentException("Rating must be between 1 and 5");
        if (minDiscount != null && (minDiscount < 1 || minDiscount > 99)) throw new IllegalArgumentException("Discount must be between 1 and 99 percent");
        String variantToken = null;
        if ((optionName == null) != (optionValue == null)) throw new IllegalArgumentException("Select both a product option and its value");
        if (optionName != null) {
            String key=optionName.trim(), value=optionValue.trim();
            if(key.isEmpty()||value.isEmpty()||key.length()>40||value.length()>80) throw new IllegalArgumentException("Product option is invalid");
            variantToken="\""+key.toLowerCase(Locale.ROOT)+"\":\""+value.toLowerCase(Locale.ROOT)+"\"";
        }
        String attributeToken=null,variantAttributeToken=null;
        if((attributeKey==null)!=(attributeValue==null)) throw new IllegalArgumentException("Select both a product detail and its value");
        if(attributeKey!=null) {
            String key=attributeKey.trim(),value=attributeValue.trim();
            if(key.isEmpty()||value.isEmpty()||key.length()>60||value.length()>80) throw new IllegalArgumentException("Product detail filter is invalid");
            ProductAttributeFacet field=getAttributeFacets(categoryFilter).stream().filter(facet->facet.key().equals(key)).findFirst()
                    .orElseThrow(()->new IllegalArgumentException("This product detail is not filterable for the selected category"));
            if(field.values().stream().noneMatch(candidate->candidate.equalsIgnoreCase(value))) throw new IllegalArgumentException("Choose an available filter value");
            String optionKey=field.variantDimension()?field.label():key;
            String pair=ProductOptionsJson.write(Map.of(optionKey,value));
            String token=pair.substring(1,pair.length()-1).toLowerCase(Locale.ROOT);
            if(field.variantDimension()) variantAttributeToken=token; else attributeToken=token;
        }
        Page<Product> productPage = products.findActiveCatalog(categoryFilter, minPrice, maxPrice, inStock, query, brandFilter, offers, minRating, minDiscount, variantToken, attributeToken,variantAttributeToken, pageable);
        List<Product> productItems = productPage.getContent();

        Map<Long, List<String>> imageUrlsByProduct = new HashMap<>();
        Map<Long, ProductRatingRow> ratingsByProduct = new HashMap<>();
        java.util.Set<Long> variantProductIds = new java.util.HashSet<>();
        Map<Long,Map<String,java.util.Set<String>>> optionValuesByProduct=new HashMap<>();
        if (!productItems.isEmpty()) {
            List<Long> productIds = productItems.stream().map(Product::getId).toList();
            for (ProductImageRow image : images.findCatalogImageUrls(productIds)) {
                imageUrlsByProduct.computeIfAbsent(image.getProductId(), ignored -> new ArrayList<>())
                        .add(image.getImageUrl());
            }
            for (ProductRatingRow rating : reviews.summarizeProducts(productIds)) {
                ratingsByProduct.put(rating.getProductId(), rating);
            }
            variantProductIds.addAll(variants.findProductIdsWithActiveVariants(productIds));
            collectOptions(variants.findAllForProducts(productIds), optionValuesByProduct);
        }

        List<CatalogProductResponse> resultItems = productItems.stream()
                .map(product -> new CatalogProductResponse(
                        product.getId(),
                        product.getName(),
                        product.getBrand(),
                        product.getDescription(),
                        product.getPrice(),
                        product.getOriginalPrice(),
                        product.getCategory().getName(),
                        List.copyOf(imageUrlsByProduct.getOrDefault(product.getId(), List.of())),
                        product.getStock() > 0,
                        ratingsByProduct.containsKey(product.getId())
                                ? ratingsByProduct.get(product.getId()).getAverageRating() : 0.0,
                        ratingsByProduct.containsKey(product.getId())
                                ? ratingsByProduct.get(product.getId()).getReviewCount() : 0L,
                        variantProductIds.contains(product.getId()), immutableOptions(optionValuesByProduct.get(product.getId())), readAttributes(product)))
                .toList();

        return new ProductPageResponse(resultItems, productPage.getNumber(), productPage.getSize(),
                productPage.getTotalElements(), productPage.getTotalPages());
    }

    @Transactional(readOnly=true)
    public List<ProductAttributeFacet> getAttributeFacets(String category) {
        String requested=category==null||category.isBlank()?null:category.trim();
        if(requested!=null&&requested.length()>100) throw new IllegalArgumentException("Category name is too long");
        Map<String,FacetAccumulator> facets=new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        List<Product> listedProducts=products.findActiveProductsForFacets(requested);
        Map<Long,List<ProductVariant>> variantsByProduct=new HashMap<>();
        if(!listedProducts.isEmpty()) for(ProductVariant variant:variants.findAllForProducts(listedProducts.stream().map(Product::getId).toList()))
            if(variant.isActive()) variantsByProduct.computeIfAbsent(variant.getProduct().getId(),ignored->new ArrayList<>()).add(variant);
        for(Product product:listedProducts) {
            String schema=product.getCategory().getAttributeSchema();
            if(schema==null||schema.isBlank()||product.getAttributeValues()==null) continue;
            try {
                JSONArray fields=new JSONArray(schema); Map<String,String> values=ProductOptionsJson.read(product.getAttributeValues());
                for(int i=0;i<fields.length();i++) {
                    var field=fields.getJSONObject(i); if(!field.optBoolean("filterable")) continue;
                    String key=field.optString("key"),value=values.get(key);
                    if((value==null||value.isBlank())&&!field.optBoolean("variantDimension")) continue;
                    String label=field.optString("label",key); Object unitObject=field.opt("unit"); String unit=unitObject==null||unitObject==org.json.JSONObject.NULL?"":unitObject.toString();
                    boolean variantDimension=field.optBoolean("variantDimension");
                    FacetAccumulator bucket=facets.computeIfAbsent(key,ignored->new FacetAccumulator(key,label,unit,variantDimension));
                    if(value!=null) for(String choice:value.split(",")) if(!choice.isBlank()) bucket.values.add(choice.trim());
                    if(field.optBoolean("variantDimension")) for(ProductVariant variant:variantsByProduct.getOrDefault(product.getId(),List.of())) {
                        String optionValue;
                        try { optionValue=ProductOptionsJson.read(variant.getOptionValues()).get(label); }
                        catch(Exception ignored) { optionValue=null; }
                        if(optionValue!=null&&!optionValue.isBlank()) bucket.values.add(optionValue);
                    }
                }
            } catch(Exception ignored) { /* Invalid legacy metadata is omitted from public filters. */ }
        }
        // Product-defined variant fields are filterable even when the category has no shared schema.
        for(Product product:listedProducts) for(ProductVariant variant:variantsByProduct.getOrDefault(product.getId(),List.of())) {
            try {
                for(var entry:ProductOptionsJson.read(variant.getOptionValues()).entrySet()) {
                    String label=entry.getKey().trim(),value=entry.getValue().trim();
                    if(label.isEmpty()||value.isEmpty()) continue;
                    String key=label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_").replaceAll("^_|_$","");
                    if(key.isEmpty()||key.length()>60) continue;
                    FacetAccumulator bucket=facets.computeIfAbsent(key,ignored->new FacetAccumulator(key,label,"",true));
                    bucket.values.add(value);
                }
            } catch(Exception ignored) { /* Invalid variant metadata is excluded from facets. */ }
        }
        return facets.values().stream().map(FacetAccumulator::toFacet).toList();
    }

    private static final class FacetAccumulator {
        private final String key,label,unit; private final boolean variantDimension;
        private final java.util.Set<String> values=new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        private FacetAccumulator(String key,String label,String unit,boolean variantDimension){this.key=key;this.label=label;this.unit=unit;this.variantDimension=variantDimension;}
        private ProductAttributeFacet toFacet(){return new ProductAttributeFacet(key,label,unit,variantDimension,List.copyOf(values));}
    }

    @Transactional(readOnly = true)
    public List<CatalogProductResponse> getActiveProductsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        List<Product> productItems = products.findActiveCatalogByIds(ids);
        Map<Long, List<String>> imageUrlsByProduct = new HashMap<>();
        Map<Long, ProductRatingRow> ratingsByProduct = new HashMap<>();
        java.util.Set<Long> variantProductIds = new java.util.HashSet<>();
        Map<Long,Map<String,java.util.Set<String>>> optionValuesByProduct=new HashMap<>();
        List<Long> productIds = productItems.stream().map(Product::getId).toList();
        if (!productIds.isEmpty()) {
            for (ProductImageRow image : images.findCatalogImageUrls(productIds)) {
                imageUrlsByProduct.computeIfAbsent(image.getProductId(), ignored -> new ArrayList<>())
                        .add(image.getImageUrl());
            }
            for (ProductRatingRow rating : reviews.summarizeProducts(productIds)) {
                ratingsByProduct.put(rating.getProductId(), rating);
            }
            variantProductIds.addAll(variants.findProductIdsWithActiveVariants(productIds));
            collectOptions(variants.findAllForProducts(productIds), optionValuesByProduct);
        }
        Map<Long, Product> byId = productItems.stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        return ids.stream().distinct().map(byId::get).filter(java.util.Objects::nonNull)
                .map(product -> new CatalogProductResponse(
                        product.getId(), product.getName(), product.getBrand(), product.getDescription(), product.getPrice(), product.getOriginalPrice(),
                        product.getCategory().getName(), List.copyOf(imageUrlsByProduct.getOrDefault(product.getId(), List.of())),
                        product.getStock() > 0,
                        ratingsByProduct.containsKey(product.getId()) ? ratingsByProduct.get(product.getId()).getAverageRating() : 0.0,
                        ratingsByProduct.containsKey(product.getId()) ? ratingsByProduct.get(product.getId()).getReviewCount() : 0L,
                        variantProductIds.contains(product.getId()), immutableOptions(optionValuesByProduct.get(product.getId())), readAttributes(product)))
                .toList();
    }

    private Map<String,String> readAttributes(Product product) {
        try { return ProductOptionsJson.read(product.getAttributeValues()); }
        catch (IllegalArgumentException ignored) { return Map.of(); }
    }

    private void collectOptions(List<ProductVariant> productVariants, Map<Long,Map<String,java.util.Set<String>>> options) {
        for(ProductVariant variant:productVariants) if(variant.isActive()) {
            try {
                ProductOptionsJson.read(variant.getOptionValues()).forEach((key,value) -> options
                        .computeIfAbsent(variant.getProduct().getId(), ignored -> new HashMap<>())
                        .computeIfAbsent(key, ignored -> new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER)).add(value));
            } catch(IllegalArgumentException ignored) { /* invalid option data is excluded from customer filters */ }
        }
    }

    private Map<String,List<String>> immutableOptions(Map<String,java.util.Set<String>> options) {
        if(options==null) return Map.of();
        Map<String,List<String>> result=new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        options.forEach((key,values)->result.put(key,List.copyOf(values)));
        return Map.copyOf(result);
    }

    private Sort toSort(String requestedSort) {
        String sort = requestedSort == null || requestedSort.isBlank()
                ? "newest"
                : requestedSort.trim().toLowerCase(Locale.ROOT);
        Sort.Direction direction;
        String property;
        switch (sort) {
            case "newest" -> { direction = Sort.Direction.DESC; property = "createdAt"; }
            case "name-asc" -> { direction = Sort.Direction.ASC; property = "name"; }
            case "price-asc" -> { direction = Sort.Direction.ASC; property = "price"; }
            case "price-desc" -> { direction = Sort.Direction.DESC; property = "price"; }
            default -> throw new IllegalArgumentException("Sort must be newest, name-asc, price-asc, or price-desc");
        }
        return Sort.by(direction, property).and(Sort.by(Sort.Direction.ASC, "id"));
    }
}
