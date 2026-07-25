package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.exception.DuplicateProductException;
import com.ikea.range.catalog.common.exception.ResourceNotFoundException;
import com.ikea.range.catalog.common.pagination.PageQuery;
import com.ikea.range.catalog.common.pagination.PagedResponse;
import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.dto.response.CreateProductResponse;
import com.ikea.range.catalog.product.dto.response.ProductResponse;
import com.ikea.range.catalog.product.model.Product;
import com.ikea.range.catalog.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductServiceImpl service;

    @Test
    void create_mapsRequestAndReturnsResponse() {
        CreateProductRequest request = new CreateProductRequest(
                "meatballs",
                "Food",
                "A classic meatballs.",
                new BigDecimal("59.99"),
                "https://ikea.com/meatballs.jpg"
        );
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateProductResponse response = service.create(request);

        assertThat(response.id()).isNotNull();
        assertThat(response.message()).isEqualTo("Product created successfully");
    }

    @Test
    void create_persistsProductWithRequestValues() {
        CreateProductRequest request = new CreateProductRequest(
                "meatballs",
                "Food",
                "A classic meatballs.",
                new BigDecimal("59.99"),
                "https://ikea.com/meatballs.jpg"
        );
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateProductResponse response = service.create(request);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository, times(1)).save(captor.capture());

        Product saved = captor.getValue();
        assertThat(saved.id()).isEqualTo(response.id());
        assertThat(saved.name()).isEqualTo("meatballs");
        assertThat(saved.category()).isEqualTo("Food");
        assertThat(saved.description()).isEqualTo("A classic meatballs.");
        assertThat(saved.price()).isEqualByComparingTo("59.99");
        assertThat(saved.imageUrl()).isEqualTo("https://ikea.com/meatballs.jpg");
    }

    @Test
    void create_rejectsDuplicateName() {
        CreateProductRequest request = new CreateProductRequest(
                "meatballs",
                "Food",
                "A classic meatballs.",
                new BigDecimal("59.99"),
                "https://ikea.com/meatballs.jpg"
        );
        when(repository.existsByNameIgnoreCase("meatballs")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateProductException.class)
                .hasMessageContaining("meatballs");

        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void getById_returnsProductDetails() {
        UUID id = UUID.randomUUID();
        Product product = new Product(id, "meatballs", "Food",
                "A classic meatballs.", new BigDecimal("59.99"), "https://ikea.com/meatballs.jpg");
        when(repository.findById(id)).thenReturn(Optional.of(product));

        ProductResponse response = service.getById(id);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.name()).isEqualTo("meatballs");
        assertThat(response.category()).isEqualTo("Food");
        assertThat(response.price()).isEqualByComparingTo("59.99");
    }

    @Test
    void getById_throwsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getAll_returnsPageWithMetadata() {
        Product product = new Product(UUID.randomUUID(), "meatballs", "Food",
                "A classic meatballs.", new BigDecimal("59.99"), "https://ikea.com/meatballs.jpg");
        PageQuery query = PageQuery.of(0, 2);
        when(repository.count()).thenReturn(5L);
        when(repository.findAll(0, 2)).thenReturn(List.of(product));

        PagedResponse<ProductResponse> page = service.getAll(query);

        assertThat(page.content()).hasSize(1);
        assertThat(page.content().getFirst().name()).isEqualTo("meatballs");
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
        assertThat(page.hasNext()).isTrue();
    }
}
