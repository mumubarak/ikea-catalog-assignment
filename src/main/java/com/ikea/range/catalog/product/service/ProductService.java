package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.dto.response.CreateProductResponse;

public interface ProductService {
    CreateProductResponse create(CreateProductRequest request);

}
