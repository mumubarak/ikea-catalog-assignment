package com.ikea.range.catalog.product.controller;

import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.service.ProductSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductSearchController.class)
class ProductSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductSearchService service;

    @Test
    void search_returnsMatches() throws Exception {
        ProductResponse meatballs = new ProductResponse(UUID.randomUUID(), "Swedish Meatballs", "Food",
                "Classic meatballs with cream sauce", new BigDecimal("34.90"), "https://ikea.com/food/meatballs.jpg");
        when(service.search("meatbal")).thenReturn(List.of(meatballs));

        mockMvc.perform(get("/search").param("query", "meatbal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Swedish Meatballs"))
                .andExpect(jsonPath("$[0].category").value("Food"));
    }

    @Test
    void search_missingQueryReturns400() throws Exception {
        mockMvc.perform(get("/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Missing parameter"));
    }
}
