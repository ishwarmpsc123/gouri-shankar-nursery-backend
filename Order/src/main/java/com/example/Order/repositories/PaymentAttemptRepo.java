
package com.example.Order.repositories;

import com.example.Order.entities.PaymentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentAttemptRepo
        extends JpaRepository<PaymentAttempt, Long> {

    Optional<PaymentAttempt> findByRazorpayOrderId(
            String razorpayOrderId
    );
}
