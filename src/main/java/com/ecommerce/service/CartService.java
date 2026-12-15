package com.ecommerce.service;

import com.ecommerce.cart.CartItem;
import com.ecommerce.cart.CartRepository;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.user.User;
import com.ecommerce.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    public CartItem addToCart(String email, Long productId, int quantity) {

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero");
        }

        User user = getUser(email);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        CartItem cartItem = cartRepository
                .findByUserAndProductId(user, productId)
                .orElse(new CartItem());

        int newQuantity = cartItem.getId() == null
                ? quantity
                : cartItem.getQuantity() + quantity;

        if (newQuantity > product.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity exceeds available stock");
        }

        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(newQuantity);

        return cartRepository.save(cartItem);
    }

    public List<CartItem> getCart(String email) {
        User user = getUser(email);
        return cartRepository.findByUser(user);
    }

    public CartItem updateCartItem(
            String email, Long cartItemId, int quantity) {

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero");
        }

        User user = getUser(email);

        CartItem cartItem = cartRepository.findByUser(user)
                .stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cart item not found"));

        if (quantity > cartItem.getProduct().getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity exceeds available stock");
        }

        cartItem.setQuantity(quantity);

        return cartRepository.save(cartItem);
    }

    public void removeFromCart(String email, Long cartItemId) {

        User user = getUser(email);

        CartItem cartItem = cartRepository.findByUser(user)
                .stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cart item not found"));

        cartRepository.delete(cartItem);
    }
}