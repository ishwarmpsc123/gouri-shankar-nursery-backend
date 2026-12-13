
package com.example.Order.controllers;

import com.example.Order.dtos.CreatePaymentRequestDto;
import com.example.Order.dtos.CreatePaymentResponseDto;
import com.example.Order.dtos.VerifyPaymentRequestDto;
import com.example.Order.services.OrderService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 1. Create Razorpay Payment Order
    @PostMapping("/create-payment")
    public ResponseEntity<CreatePaymentResponseDto> createPayment(
            @RequestBody CreatePaymentRequestDto request,
            @RequestHeader("Authorization") String token) {

        CreatePaymentResponseDto response =
                orderService.createPayment(request, token);

        return ResponseEntity.ok(response);
    }

    // 2. Verify Razorpay Payment
    @PostMapping("/verify-payment")
    public ResponseEntity<String> verifyPayment(
            @RequestBody VerifyPaymentRequestDto request,
            @RequestHeader("Authorization") String token) {

        String response =
                orderService.verifyPayment(request, token);

        return ResponseEntity.ok(response);
    }
}
