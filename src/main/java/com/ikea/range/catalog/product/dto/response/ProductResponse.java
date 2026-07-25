package com.ikea.range.catalog.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Full product details")
public record ProductResponse(

        @Schema(description = "Product id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Product name", example = "meatballs")
        String name,

        @Schema(description = "Product category", example = "Food")
        String category,

        @Schema(description = "Product description", example = "A classic meatballs.")
        String description,

        @Schema(description = "Unit price", example = "59.99")
        BigDecimal price,

        @Schema(description = "Product image URL", example = "https://ikea.com/meatballs.jpg")
        String imageUrl
) {
}
