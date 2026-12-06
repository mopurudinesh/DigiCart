package com.digicart.catalog.product.dto;

import java.util.List;

public record ProductAttributeFacet(String key,String label,String unit,boolean variantDimension,List<String> values) { }
