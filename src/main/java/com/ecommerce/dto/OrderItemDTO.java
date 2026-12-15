package com.ecommerce.dto;

import java.math.BigDecimal;

public class OrderItemDTO {

    private Long id;
    private ProductDTO product;
    private int quantity;
    private BigDecimal price;
    private BigDecimal subtotal;

    public OrderItemDTO() {
    }

    public OrderItemDTO(
            Long id,
            ProductDTO product,
            int quantity,
            BigDecimal price,
            BigDecimal subtotal) {

        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = subtotal;
    }

    public Long getId() {
        return id;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}