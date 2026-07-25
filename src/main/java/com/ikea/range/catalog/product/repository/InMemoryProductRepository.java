package com.ikea.range.catalog.product.repository;

import com.ikea.range.catalog.product.model.Product;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

@Repository
public class InMemoryProductRepository implements ProductRepository {

    // Primary store, for O(1) id lookups.
    private final Map<UUID, Product> byId = new ConcurrentHashMap<>();

    // Name-ordered index. Products stay pre-sorted, so listing is a plain slice with no per-call sort,
    // and the case-insensitive comparator also gives us an O(log n) duplicate-name check.
    // Kept consistent with byId because names are unique (enforced in the service) and products are immutable.
    private final NavigableMap<String, Product> byName =
            new ConcurrentSkipListMap<>(String.CASE_INSENSITIVE_ORDER);

    @Override
    public Product save(Product product) {
        byId.put(product.id(), product);
        byName.put(product.name(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(byName.values());
    }

    @Override
    public List<Product> findAll(int offset, int limit) {
        // Already ordered by name, so just walk the requested window.
        return byName.values().stream()
                .skip(offset)
                .limit(limit)
                .toList();
    }

    @Override
    public long count() {
        return byId.size();
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return byName.containsKey(name);
    }
}
