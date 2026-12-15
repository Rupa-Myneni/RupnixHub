package com.ecommerce.dto;

import com.ecommerce.user.User;
import com.ecommerce.entity.Product;
import com.ecommerce.cart.CartItem;
import com.ecommerce.order.Order;
import com.ecommerce.order.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public class DTOMapper {

    public static UserDTO toUserDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    public static ProductDTO toProductDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity()
        );
    }

    public static CartItemDTO toCartItemDTO(CartItem cartItem) {

        BigDecimal subtotal = cartItem.getProduct()
                .getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        return new CartItemDTO(
                cartItem.getId(),
                toProductDTO(cartItem.getProduct()),
                cartItem.getQuantity(),
                subtotal
        );
    }

    public static OrderItemDTO toOrderItemDTO(OrderItem item) {

        BigDecimal subtotal = item.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new OrderItemDTO(
                item.getId(),
                toProductDTO(item.getProduct()),
                item.getQuantity(),
                item.getPrice(),
                subtotal
        );
    }

    public static OrderDTO toOrderDTO(Order order) {

        List<OrderItemDTO> items = order.getItems()
                .stream()
                .map(DTOMapper::toOrderItemDTO)
                .toList();

        return new OrderDTO(
                order.getId(),
                toUserDTO(order.getUser()),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate(),
                items
        );
    }
}