package com.ikea.range.catalog.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Result of creating a product")
public record CreateProductResponse(

        @Schema(description = "Generated product id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Human-readable status message", example = "Product created successfully")
        String message
) {
}
