package com.ecommerce.service;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // Test 1: Save a product
    @Test
    void testSaveProduct() {

        Product product = new Product();

        product.setName("Test Laptop");
        product.setDescription("Test laptop description");
        product.setPrice(new BigDecimal("50000"));
        product.setQuantity(10);

        when(productRepository.save(product)).thenReturn(product);

        Product savedProduct = productService.saveProduct(product);

        assertEquals("Test Laptop", savedProduct.getName());
        assertEquals(new BigDecimal("50000"), savedProduct.getPrice());
        assertEquals(10, savedProduct.getQuantity());
    }

    // Test 2: Retrieve a product by ID
    @Test
    void testGetProductById() {

        Product product = new Product();

        product.setId(1L);
        product.setName("Gaming Laptop");
        product.setDescription("High performance gaming laptop");
        product.setPrice(new BigDecimal("75000"));
        product.setQuantity(5);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product foundProduct = productService.getProductById(1L);

        assertEquals(1L, foundProduct.getId());
        assertEquals("Gaming Laptop", foundProduct.getName());
        assertEquals(new BigDecimal("75000"), foundProduct.getPrice());
        assertEquals(5, foundProduct.getQuantity());
    }

    // Test 3: Product not found
    @Test
    void testGetProductByIdNotFound() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.getProductById(999L)
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    // Test 4: Update an existing product
    @Test
    void testUpdateProduct() {

        Product existingProduct = new Product();

        existingProduct.setId(2L);
        existingProduct.setName("Old Laptop");
        existingProduct.setDescription("Old description");
        existingProduct.setPrice(new BigDecimal("40000"));
        existingProduct.setQuantity(5);

        Product updatedProduct = new Product();

        updatedProduct.setName("New Laptop");
        updatedProduct.setDescription("Updated laptop description");
        updatedProduct.setPrice(new BigDecimal("60000"));
        updatedProduct.setQuantity(10);

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        Product result = productService.updateProduct(2L, updatedProduct);

        assertEquals("New Laptop", result.getName());
        assertEquals("Updated laptop description", result.getDescription());
        assertEquals(new BigDecimal("60000"), result.getPrice());
        assertEquals(10, result.getQuantity());
    }

    // Test 5: Delete an existing product
    @Test
    void testDeleteProduct() {

        Product product = new Product();

        product.setId(3L);
        product.setName("Old Phone");
        product.setDescription("Old phone description");
        product.setPrice(new BigDecimal("20000"));
        product.setQuantity(8);

        when(productRepository.findById(3L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(3L);

        verify(productRepository).delete(product);
    }
}