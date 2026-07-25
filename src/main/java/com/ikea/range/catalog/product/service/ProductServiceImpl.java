package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.exception.DuplicateProductException;
import com.ikea.range.catalog.common.exception.ResourceNotFoundException;
import com.ikea.range.catalog.common.pagination.PageQuery;
import com.ikea.range.catalog.common.pagination.PagedResponse;
import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.dto.response.CreateProductResponse;
import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.mapper.ProductMapper;
import com.ikea.range.catalog.product.model.Product;
import com.ikea.range.catalog.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public CreateProductResponse create(CreateProductRequest request) {

        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateProductException(request.name());
        }

        Product product = ProductMapper.toModel(request);

        repository.save(product);

        return new CreateProductResponse(
                product.id(),
                "Product created successfully"
        );
    }

    @Override
    public ProductResponse getById(UUID id) {

        return repository.findById(id)
                .map(ProductMapper::toResponse)
                .orElseThrow(() -> ResourceNotFoundException.product(id));
    }

    @Override
    public PagedResponse<ProductResponse> getAll(PageQuery query) {

        long total = repository.count();

        List<ProductResponse> content = repository.findAll(query.offset(), query.size())
                .stream()
                .map(ProductMapper::toResponse)
                .toList();

        log.debug("Listed products: page={} size={} returned={} total={}",
                query.page(), query.size(), content.size(), total);

        return PagedResponse.of(content, query, total);
    }
}
