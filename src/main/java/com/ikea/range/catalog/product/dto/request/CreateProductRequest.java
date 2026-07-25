package com.ikea.range.catalog.product.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

@Schema(description = "Payload for creating a catalog product")
public record CreateProductRequest(

        @Schema(description = "Product name", example = "meatballs")
        @NotBlank(message = "name is required")
        @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
        String name,

        @Schema(description = "Product category", example = "Food")
        @NotBlank(message = "category is required")
        @Size(min = 2, max = 100, message = "category must be between 2 and 100 characters")
        String category,

        @Schema(description = "Product description", example = "A classic meatballs.")
        @NotBlank(message = "description is required")
        @Size(min = 2, max = 1000, message = "description must be between 2 and 1000 characters")
        String description,

        @Schema(description = "Unit price", example = "59.99")
        @NotNull(message = "price is required")
        @DecimalMin(value = "0.01", message = "price must be at least 0.01")
        @DecimalMax(value = "9999999.99", message = "price must not exceed 9999999.99")
        @Digits(integer = 7, fraction = 2, message = "price must have at most 7 integer digits and 2 decimals")
        BigDecimal price,

        @Schema(description = "Product image URL (https)", example = "https://ikea.com/meatballs.jpg")
        @NotBlank(message = "imageUrl is required")
        @Size(max = 2048, message = "imageUrl must not exceed 2048 characters")
        @URL(protocol = "https", message = "imageUrl must be a valid https URL")
        String imageUrl
) {
}
