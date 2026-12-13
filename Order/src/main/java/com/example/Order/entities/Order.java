
package com.example.Order.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    private Long productId;
    private Long userId;

    private String address;
    private String userName;
    private String productName;

    private Long price;
    private Long quantity;
    private Long totalAmount;

    // Razorpay Payment Details
    private String razorpayOrderId;
    @Column(unique = true)
    private String paymentId;
    private String paymentStatus;
}
