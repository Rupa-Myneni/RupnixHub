package com.ecommerce.service;

import com.ecommerce.cart.CartItem;
import com.ecommerce.cart.CartRepository;
import com.ecommerce.entity.Product;
import com.ecommerce.order.Order;
import com.ecommerce.order.OrderRepository;
import com.ecommerce.user.User;
import com.ecommerce.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    // Test 1: Successfully place an order
    @Test
    void testPlaceOrder() {

        String email = "customer@example.com";

        User user = new User();
        user.setName("Test Customer");
        user.setEmail(email);

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Laptop");
        product.setPrice(new BigDecimal("50000"));
        product.setQuantity(10);

        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUser(user))
                .thenReturn(List.of(cartItem));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.placeOrder(email);

        assertEquals(new BigDecimal("100000"), result.getTotalAmount());
        assertEquals("PENDING", result.getStatus());
        assertEquals(1, result.getItems().size());
        assertEquals(2, result.getItems().get(0).getQuantity());

        // Stock should decrease from 10 to 8
        assertEquals(8, product.getQuantity());

        verify(orderRepository).save(any(Order.class));
        verify(cartRepository).deleteAll(List.of(cartItem));
    }

    // Test 2: Reject order when cart is empty
    @Test
    void testPlaceOrderWithEmptyCart() {

        String email = "customer@example.com";

        User user = new User();
        user.setEmail(email);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUser(user))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.placeOrder(email)
        );

        assertEquals(400, exception.getStatusCode().value());
        assertEquals("Your cart is empty", exception.getReason());

        verify(orderRepository, never()).save(any(Order.class));
    }

    // Test 3: Reject order when stock is insufficient
    @Test
    void testPlaceOrderWithInsufficientStock() {

        String email = "customer@example.com";

        User user = new User();
        user.setEmail(email);

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Laptop");
        product.setPrice(new BigDecimal("50000"));
        product.setQuantity(1);

        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(3);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUser(user))
                .thenReturn(List.of(cartItem));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.placeOrder(email)
        );

        assertEquals(400, exception.getStatusCode().value());

        verify(orderRepository, never()).save(any(Order.class));
        verify(cartRepository, never()).deleteAll(anyList());
    }

    // Test 4: Retrieve customer order history
    @Test
    void testGetMyOrders() {

        String email = "customer@example.com";

        User user = new User();
        user.setEmail(email);

        Order order = new Order();
        order.setUser(user);
        order.setStatus("PENDING");
        order.setTotalAmount(new BigDecimal("50000"));

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByUserOrderByOrderDateDesc(user))
                .thenReturn(List.of(order));

        List<Order> result = orderService.getMyOrders(email);

        assertEquals(1, result.size());
        assertEquals("PENDING", result.get(0).getStatus());
        assertEquals(new BigDecimal("50000"), result.get(0).getTotalAmount());
    }
}