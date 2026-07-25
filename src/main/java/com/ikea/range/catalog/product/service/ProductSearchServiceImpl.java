package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.search.SearchProperties;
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

    private final ProductRepository repository;
    private final ProductSearchScorer scorer;
    private final double threshold;

    public ProductSearchServiceImpl(ProductRepository repository, ProductSearchScorer scorer,
                                    SearchProperties properties) {
        this.repository = repository;
        this.scorer = scorer;
        this.threshold = properties.threshold();
    }

    @Override
    public List<ProductResponse> search(String query) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        List<ProductResponse> results = repository.findAll().stream()
                .map(product -> new Scored(product, scorer.relevance(query, product)))
                .filter(scored -> scored.score() >= threshold)
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .map(scored -> ProductMapper.toResponse(scored.product()))
                .toList();

        log.info("Search query='{}' matched {} product(s)", query, results.size());
        return results;
    }

    private record Scored(Product product, double score) {
    }
}
