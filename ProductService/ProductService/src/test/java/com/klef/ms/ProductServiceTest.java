package com.klef.ms;

import com.klef.ms.dto.ProductRequest;
import com.klef.ms.dto.ProductResponse;
import com.klef.ms.entity.Product;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.repository.ProductRepository;
import com.klef.ms.service.ProductServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductServiceImpl using Mockito.
 * No Spring context needed – fast, isolated tests.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;
    private ProductRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("Clean Code eBook")
                .category("Books")
                .price(29.99)
                .quantity(100)
                .build();

        sampleRequest = new ProductRequest();
        sampleRequest.setName("Clean Code eBook");
        sampleRequest.setCategory("Books");
        sampleRequest.setPrice(29.99);
        sampleRequest.setQuantity(100);
    }

    // ──────────────────────────────────────────────────────────────
    //  saveProduct
    // ──────────────────────────────────────────────────────────────

    @Test
    void saveProduct_shouldReturnSavedProductResponse() {
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponse response = productService.saveProduct(sampleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Clean Code eBook");
        assertThat(response.getCategory()).isEqualTo("Books");
        assertThat(response.getPrice()).isEqualTo(29.99);
        assertThat(response.getQuantity()).isEqualTo(100);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void saveProduct_shouldPersistAllFields() {
        ProductRequest req = new ProductRequest();
        req.setName("Java Mastery");
        req.setCategory("Software");
        req.setPrice(49.99);
        req.setQuantity(50);

        Product saved = Product.builder().id(2L).name("Java Mastery")
                .category("Software").price(49.99).quantity(50).build();
        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductResponse response = productService.saveProduct(req);

        assertThat(response.getName()).isEqualTo("Java Mastery");
        assertThat(response.getCategory()).isEqualTo("Software");
        assertThat(response.getPrice()).isEqualTo(49.99);
        assertThat(response.getQuantity()).isEqualTo(50);
    }

    // ──────────────────────────────────────────────────────────────
    //  getAllProducts
    // ──────────────────────────────────────────────────────────────

    @Test
    void getAllProducts_shouldReturnListOfProducts() {
        Product p2 = Product.builder().id(2L).name("Spring Boot").category("Tech").price(19.99).quantity(200).build();
        when(productRepository.findAll()).thenReturn(Arrays.asList(sampleProduct, p2));

        List<ProductResponse> result = productService.getAllProducts();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Clean Code eBook");
        assertThat(result.get(1).getName()).isEqualTo("Spring Boot");
    }

    @Test
    void getAllProducts_whenEmpty_shouldReturnEmptyList() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<ProductResponse> result = productService.getAllProducts();

        assertThat(result).isEmpty();
    }

    // ──────────────────────────────────────────────────────────────
    //  getProductById
    // ──────────────────────────────────────────────────────────────

    @Test
    void getProductById_whenExists_shouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        ProductResponse response = productService.getProductById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Clean Code eBook");
    }

    @Test
    void getProductById_whenNotFound_shouldThrowResourceNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ──────────────────────────────────────────────────────────────
    //  updateProduct
    // ──────────────────────────────────────────────────────────────

    @Test
    void updateProduct_whenExists_shouldReturnUpdatedProduct() {
        ProductRequest updateReq = new ProductRequest();
        updateReq.setName("Clean Code v2");
        updateReq.setCategory("Books");
        updateReq.setPrice(34.99);
        updateReq.setQuantity(80);

        Product updated = Product.builder().id(1L).name("Clean Code v2")
                .category("Books").price(34.99).quantity(80).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updated);

        ProductResponse response = productService.updateProduct(1L, updateReq);

        assertThat(response.getName()).isEqualTo("Clean Code v2");
        assertThat(response.getPrice()).isEqualTo(34.99);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateProduct_whenNotFound_shouldThrowResourceNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(99L, sampleRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ──────────────────────────────────────────────────────────────
    //  deleteProduct
    // ──────────────────────────────────────────────────────────────

    @Test
    void deleteProduct_whenExists_shouldDeleteSuccessfully() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        doNothing().when(productRepository).delete(sampleProduct);

        assertThatCode(() -> productService.deleteProduct(1L)).doesNotThrowAnyException();

        verify(productRepository, times(1)).delete(sampleProduct);
    }

    @Test
    void deleteProduct_whenNotFound_shouldThrowResourceNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
