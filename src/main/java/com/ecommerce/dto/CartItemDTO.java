package com.ecommerce.dto;

import java.math.BigDecimal;

public class CartItemDTO {

    private Long id;
    private ProductDTO product;
    private int quantity;
    private BigDecimal subtotal;

    public CartItemDTO() {
    }

    public CartItemDTO(
            Long id,
            ProductDTO product,
            int quantity,
            BigDecimal subtotal) {

        this.id = id;
        this.product = product;
        this.quantity = quantity;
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

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}