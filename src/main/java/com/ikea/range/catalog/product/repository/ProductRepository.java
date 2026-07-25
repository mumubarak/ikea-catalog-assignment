package com.ikea.range.catalog.product.repository;


import com.ikea.range.catalog.product.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(UUID id);

    // Every product, name-ordered. Used by full-scan features like search.
    List<Product> findAll();

    // Ordered page slice; offset/limit keep this free of any pagination DTO.
    List<Product> findAll(int offset, int limit);

    long count();

    boolean existsByNameIgnoreCase(String name);

}
