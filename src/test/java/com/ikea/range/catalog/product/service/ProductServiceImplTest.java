package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.exception.DuplicateProductException;
import com.ikea.range.catalog.product.dto.request.CreateProductRequest;
import com.ikea.range.catalog.product.dto.response.CreateProductResponse;
import com.ikea.range.catalog.product.model.Product;
import com.ikea.range.catalog.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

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
}
