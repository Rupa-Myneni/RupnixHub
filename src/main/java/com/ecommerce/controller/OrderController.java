package com.ecommerce.controller;

import com.ecommerce.order.Order;
import com.ecommerce.dto.OrderDTO;
import com.ecommerce.dto.DTOMapper;
import com.ecommerce.service.OrderService;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
    name = "Orders",
    description = "APIs for placing orders and viewing customer order history"
)
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place a new order
    @PostMapping("/place")
    public ResponseEntity<OrderDTO> placeOrder(
            Authentication authentication) {

        Order order = orderService.placeOrder(
                authentication.getName()
        );

        return ResponseEntity.ok(
                DTOMapper.toOrderDTO(order)
        );
    }

    // View the logged-in customer's orders
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getMyOrders(
            Authentication authentication) {

        List<OrderDTO> orders = orderService
                .getMyOrders(authentication.getName())
                .stream()
                .map(DTOMapper::toOrderDTO)
                .toList();

        return ResponseEntity.ok(orders);
    }
    // View all orders (Admin only)
@GetMapping("/admin/all")
public ResponseEntity<List<OrderDTO>> getAllOrders() {

    List<OrderDTO> orders = orderService
            .getAllOrders()
            .stream()
            .map(DTOMapper::toOrderDTO)
            .toList();

    return ResponseEntity.ok(orders);
}
}