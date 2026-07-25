package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.pagination.PageQuery;
import com.ikea.range.catalog.common.pagination.PagedResponse;
import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.dto.response.CreateProductResponse;
import com.ikea.range.catalog.product.dto.response.ProductResponse;

import java.util.UUID;

public interface ProductService {
    CreateProductResponse create(CreateProductRequest request);

    ProductResponse getById(UUID id);

    PagedResponse<ProductResponse> getAll(PageQuery query);

}
