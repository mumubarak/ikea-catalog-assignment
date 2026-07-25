package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.exception.DuplicateProductException;
import com.ikea.range.catalog.common.exception.ResourceNotFoundException;
import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.dto.response.CreateProductResponse;
import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.mapper.ProductMapper;
import com.ikea.range.catalog.product.model.Product;
import com.ikea.range.catalog.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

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
}
