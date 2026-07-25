package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.product.dto.response.ProductResponse;

import java.util.List;

public interface ProductSearchService {

    // Products matching the query, best match first. Empty when the query is blank.
    List<ProductResponse> search(String query);
}
