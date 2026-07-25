package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.search.FuzzyMatcher;
import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.mapper.ProductMapper;
import com.ikea.range.catalog.product.model.Product;
import com.ikea.range.catalog.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class ProductSearchServiceImpl implements ProductSearchService {

    private static final Logger log = LoggerFactory.getLogger(ProductSearchServiceImpl.class);

    // Minimum relevance to be considered a match.
    private static final double MATCH_THRESHOLD = 0.6;

    private final ProductRepository repository;
    private final FuzzyMatcher matcher;

    public ProductSearchServiceImpl(ProductRepository repository, FuzzyMatcher matcher) {
        this.repository = repository;
        this.matcher = matcher;
    }

    @Override
    public List<ProductResponse> search(String query) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        List<ProductResponse> results = repository.findAll().stream()
                .map(product -> new Scored(product, relevance(query, product)))
                .filter(scored -> scored.score() >= MATCH_THRESHOLD)
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .map(scored -> ProductMapper.toResponse(scored.product()))
                .toList();

        log.info("Search query='{}' matched {} product(s)", query, results.size());
        return results;
    }

    // Best match across the fields a shopper would search by.
    private double relevance(String query, Product product) {
        return Math.max(
                matcher.score(query, product.name()),
                matcher.score(query, product.category()));
    }

    private record Scored(Product product, double score) {
    }
}
