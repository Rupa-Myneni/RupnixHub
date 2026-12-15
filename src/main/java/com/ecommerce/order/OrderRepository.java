package com.ecommerce.order;

import com.ecommerce.user.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Get orders belonging to a specific customer
    List<Order> findByUserOrderByOrderDateDesc(User user);

    // Get all orders for admin, newest first
    List<Order> findAllByOrderByOrderDateDesc();

}