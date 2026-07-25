package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.search.DamerauLevenshteinFuzzyMatcher;
import com.ikea.range.catalog.common.search.SearchProperties;
import com.ikea.range.catalog.common.search.TextNormalizer;
import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.model.Product;
import com.ikea.range.catalog.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ProductSearchServiceImplTest {

    @Mock
    private ProductRepository repository;

    // Real matcher: search behaviour is only meaningful with a real scoring algorithm.
    private ProductSearchService service;

    private final Product meatballs = product("Swedish Meatballs");
    private final Product jam = product("Lingonberry Jam");

    private ProductSearchServiceImpl newService() {
        SearchProperties properties = new SearchProperties(0.6);
        ProductSearchScorer scorer = new ProductSearchScorer(
                new TextNormalizer(), new DamerauLevenshteinFuzzyMatcher(), properties);
        return new ProductSearchServiceImpl(repository, scorer, properties);
    }

    void setUp() {
        service = newService();
        lenient().when(repository.findAll()).thenReturn(List.of(meatballs, jam));
    }

    @Test
    void findsProductDespiteTypo() {
        setUp();

        List<ProductResponse> results = service.search("meatbals");

        assertThat(results).extracting(ProductResponse::name).containsExactly("Swedish Meatballs");
    }

    @Test
    void ranksBetterMatchFirst() {
        setUp();

        List<ProductResponse> results = service.search("meatballs");

        assertThat(results).isNotEmpty();
        assertThat(results.getFirst().name()).isEqualTo("Swedish Meatballs");
    }

    @Test
    void findsProductForMultiWordQuery() {
        setUp();

        List<ProductResponse> results = service.search("swedish meatballs");

        assertThat(results).extracting(ProductResponse::name).containsExactly("Swedish Meatballs");
    }

    @Test
    void returnsEmptyForBlankQuery() {
        service = newService();

        assertThat(service.search("  ")).isEmpty();
    }

    private static Product product(String name) {
        return new Product(UUID.randomUUID(), name, "Food",
                name + " description", new BigDecimal("10.00"), "https://ikea.com/x.jpg");
    }
}
