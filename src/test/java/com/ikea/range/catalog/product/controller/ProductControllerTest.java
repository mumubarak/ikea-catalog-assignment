package com.ikea.range.catalog.product.controller;

import com.ikea.range.catalog.common.exception.ResourceNotFoundException;
import com.ikea.range.catalog.common.pagination.PageQuery;
import com.ikea.range.catalog.common.pagination.PagedResponse;
import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    @Test
    void getProduct_returns200WithBody() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        when(service.getById(id)).thenReturn(new ProductResponse(
                id, "Swedish Meatballs", "Food", "Classic Meatballs.",
                new BigDecimal("34.90"), "https://ikea.com/food/Meatballs.jpg"));

        mockMvc.perform(get("/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Swedish Meatballs"))
                .andExpect(jsonPath("$.category").value("Food"))
                .andExpect(jsonPath("$.price").value(34.90));
    }

    @Test
    void getProducts_returnsPage() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        ProductResponse product = new ProductResponse(
                id, "Swedish Meatballs", "Food", "Classic Meatballs.",
                new BigDecimal("34.90"), "https://ikea.com/food/Meatballs.jpg");
        when(service.getAll(any(PageQuery.class)))
                .thenReturn(PagedResponse.of(List.of(product), PageQuery.of(0, 20), 1));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Swedish Meatballs"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void getProduct_returns404WhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.getById(id)).thenThrow(ResourceNotFoundException.product(id));

        mockMvc.perform(get("/products/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not found"))
                .andExpect(jsonPath("$.message").value("Product not found: " + id));
    }
}
