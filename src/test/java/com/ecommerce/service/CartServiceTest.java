package com.ecommerce.service;

import com.ecommerce.cart.CartItem;
import com.ecommerce.cart.CartRepository;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.user.User;
import com.ecommerce.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    // Test 1: Add a new product to the cart
    @Test
    void testAddToCart() {

        String email = "customer@example.com";

        User user = new User();
        user.setName("Test Customer");
        user.setEmail(email);

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Laptop");
        product.setDescription("Test laptop description");
        product.setPrice(new BigDecimal("50000"));
        product.setQuantity(10);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserAndProductId(user, 1L))
                .thenReturn(Optional.empty());

        when(cartRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItem result = cartService.addToCart(email, 1L, 2);

        assertEquals("Test Laptop", result.getProduct().getName());
        assertEquals(2, result.getQuantity());
        assertEquals(email, result.getUser().getEmail());
    }

    // Test 2: Increase quantity of an existing cart item
    @Test
    void testAddExistingProductToCart() {

        String email = "customer@example.com";

        User user = new User();
        user.setName("Test Customer");
        user.setEmail(email);

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Laptop");
        product.setDescription("Test laptop description");
        product.setPrice(new BigDecimal("50000"));
        product.setQuantity(10);

        CartItem existingItem = new CartItem();

        // Assign an ID to identify this as an existing cart item
        existingItem.setId(1L);

        existingItem.setUser(user);
        existingItem.setProduct(product);
        existingItem.setQuantity(2);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserAndProductId(user, 1L))
                .thenReturn(Optional.of(existingItem));

        when(cartRepository.save(existingItem))
                .thenReturn(existingItem);

        CartItem result = cartService.addToCart(email, 1L, 3);

        assertEquals(5, result.getQuantity());
    }
}