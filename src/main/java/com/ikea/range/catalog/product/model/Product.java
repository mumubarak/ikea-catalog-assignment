package com.ikea.range.catalog.product.model;

import java.math.BigDecimal;
import java.util.UUID;

public record Product(
        UUID id,
        String name,
        String category,
        String description,
        BigDecimal price,
        String imageUrl
) {
}
