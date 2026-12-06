package com.digicart.cart.dto;

import java.math.BigDecimal;
import java.util.Map;

public record CartItemResponse(long productId, String productName, String categoryName,
                               String imageUrl, BigDecimal unitPrice, int quantity,
                               BigDecimal lineTotal, int availableStock, Long variantId,
                               String variantLabel, Map<String,String> variantOptions,
                               String variantDescription) { }
