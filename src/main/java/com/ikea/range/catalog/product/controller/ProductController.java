package com.ikea.range.catalog.product.controller;

import com.ikea.range.catalog.common.exception.ErrorResponse;
import com.ikea.range.catalog.common.pagination.PageQuery;
import com.ikea.range.catalog.common.pagination.PagedResponse;
import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.dto.response.CreateProductResponse;
import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/products")
@Tag(name = "Products", description = "Operations for managing catalog products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a product", description = "Adds a new product to the catalog.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Product name already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CreateProductResponse createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "List products", description = "Returns a paginated list of products.")
    @ApiResponse(responseCode = "200", description = "Page of products")
    public PagedResponse<ProductResponse> getProducts(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        log.info("GET /products page={} size={}", page, size);
        return service.getAll(PageQuery.of(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a product", description = "Returns details for a single product by id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ProductResponse getProduct(@PathVariable UUID id) {

        return service.getById(id);
    }
}
