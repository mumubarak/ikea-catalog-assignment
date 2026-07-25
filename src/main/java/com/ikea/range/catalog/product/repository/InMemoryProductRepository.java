package com.ikea.range.catalog.product.repository;


import com.ikea.range.catalog.product.model.Product;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final Map<UUID, Product> storage = new ConcurrentHashMap<>();

    @Override
    public Product save(Product product) {

        storage.put(product.id(), product);

        return product;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return storage.values().stream()
                .anyMatch(product -> product.name().equalsIgnoreCase(name));
    }

}
