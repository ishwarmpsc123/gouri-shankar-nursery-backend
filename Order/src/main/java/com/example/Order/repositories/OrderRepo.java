package com.example.Order.repositories;

import com.example.Order.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepo extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderId(Long orderId);

    Optional<Order> findByPaymentId(String paymentId);

    boolean existsByPaymentId(String paymentId);
}