package com.ecommerce.controller;

import com.ecommerce.cart.CartItem;
import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.dto.DTOMapper;
import com.ecommerce.service.CartService;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(
    name = "Shopping Cart",
    description = "APIs for adding, viewing, updating and removing cart items"
)
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Add product to cart
    @PostMapping("/add")
    public ResponseEntity<CartItemDTO> addToCart(
            Authentication authentication,
            @Valid @RequestBody CartRequest request) {

        CartItem cartItem = cartService.addToCart(
                authentication.getName(),
                request.productId(),
                request.quantity()
        );

        return ResponseEntity.ok(
                DTOMapper.toCartItemDTO(cartItem)
        );
    }

    // View cart
    @GetMapping
    public ResponseEntity<List<CartItemDTO>> getCart(
            Authentication authentication) {

        List<CartItemDTO> cartItems = cartService
                .getCart(authentication.getName())
                .stream()
                .map(DTOMapper::toCartItemDTO)
                .toList();

        return ResponseEntity.ok(cartItems);
    }

    // Update cart item quantity
    @PutMapping("/update/{cartItemId}")
    public ResponseEntity<CartItemDTO> updateCartItem(
            Authentication authentication,
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartRequest request) {

        CartItem updatedItem = cartService.updateCartItem(
                authentication.getName(),
                cartItemId,
                request.quantity()
        );

        return ResponseEntity.ok(
                DTOMapper.toCartItemDTO(updatedItem)
        );
    }

    // Remove item from cart
    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<Map<String, String>> removeFromCart(
            Authentication authentication,
            @PathVariable Long cartItemId) {

        cartService.removeFromCart(
                authentication.getName(),
                cartItemId
        );

        return ResponseEntity.ok(
                Map.of("message", "Item removed from cart successfully!")
        );
    }

    public record CartRequest(
            @NotNull(message = "Product ID is required")
            @Positive(message = "Product ID must be positive")
            Long productId,

            @Positive(message = "Quantity must be greater than zero")
            int quantity
    ) {
    }

    public record UpdateCartRequest(
            @Positive(message = "Quantity must be greater than zero")
            int quantity
    ) {
    }
}