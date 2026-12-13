
package com.example.Order.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Table(name = "pending_payments")
public class PaymentAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String razorpayOrderId;

    private Long productId;
    private Long userId;

    private String userName;
    private String address;
    private String productName;

    private Long price;
    private Long quantity;
    private Long totalAmount;

    private String paymentStatus;
}
