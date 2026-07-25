package com.ikea.range.catalog.product.repository;


import com.ikea.range.catalog.product.model.Product;

public interface ProductRepository {

    Product save(Product product);

    boolean existsByNameIgnoreCase(String name);

}
