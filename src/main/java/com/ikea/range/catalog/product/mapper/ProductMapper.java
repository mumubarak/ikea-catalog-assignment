package com.ikea.range.catalog.product.mapper;



import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.model.Product;

import java.util.UUID;

public final class ProductMapper {

    private ProductMapper() {
    }

    public static Product toModel(CreateProductRequest request) {

        return new Product(
                UUID.randomUUID(),
                request.name(),
                request.category(),
                request.description(),
                request.price(),
                request.imageUrl()
        );
    }
}
