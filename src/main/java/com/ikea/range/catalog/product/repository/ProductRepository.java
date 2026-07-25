package com.ikea.range.catalog.product.repository;


import com.ikea.range.catalog.product.model.Product;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(UUID id);

    boolean existsByNameIgnoreCase(String name);

}
