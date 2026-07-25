package com.ikea.range.catalog.product.controller;

import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.service.ProductSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/search")
@Tag(name = "Search", description = "Fuzzy product search")
public class ProductSearchController {

    private static final Logger log = LoggerFactory.getLogger(ProductSearchController.class);

    private final ProductSearchService service;

    public ProductSearchController(ProductSearchService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Search products",
            description = "Returns products matching the query, tolerating typos, ranked best-match first.")
    public List<ProductResponse> search(@RequestParam String query) {

        log.info("GET /search query='{}'", query);
        return service.search(query);
    }
}
