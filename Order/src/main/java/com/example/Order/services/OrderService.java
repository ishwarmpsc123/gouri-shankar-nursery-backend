
package com.example.Order.services;

import com.example.Order.dtos.CreatePaymentRequestDto;
import com.example.Order.dtos.CreatePaymentResponseDto;
import com.example.Order.dtos.VerifyPaymentRequestDto;
import com.example.Order.dtos.UserResponseDto;
import com.example.Order.dtos.ProductResponseDto;

import com.example.Order.entities.Order;
import com.example.Order.entities.PaymentAttempt;

import com.example.Order.repositories.OrderRepo;
import com.example.Order.repositories.PaymentAttemptRepo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepo orderRepo;
    private final PaymentAttemptRepo paymentAttemptRepo;
    private final RestTemplate restTemplate;
    private final RazorpayService razorpayService;

    private final String authServiceUrl;
    private final String productServiceUrl;

    public OrderService(
            OrderRepo orderRepo,
            PaymentAttemptRepo paymentAttemptRepo,
            RestTemplate restTemplate,
            RazorpayService razorpayService,

            @Value("${AUTH_SERVICE_URL:http://localhost:8063/auth/me}")
            String authServiceUrl,

            @Value("${PRODUCT_SERVICE_URL:http://localhost:8062/product/}")
            String productServiceUrl) {

        this.orderRepo = orderRepo;
        this.paymentAttemptRepo = paymentAttemptRepo;
        this.restTemplate = restTemplate;
        this.razorpayService = razorpayService;

        this.authServiceUrl = authServiceUrl;
        this.productServiceUrl = productServiceUrl;
    }

    // 1. Get Logged-in User
    private UserResponseDto getUserDetails(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<UserResponseDto> response =
                restTemplate.exchange(
                        authServiceUrl,
                        HttpMethod.GET,
                        entity,
                        UserResponseDto.class
                );

        UserResponseDto user = response.getBody();

        if (user == null || user.getId() == null) {
            throw new RuntimeException("User details not found");
        }

        return user;
    }

    // 2. Get Product Details
    private ProductResponseDto getProductDetails(Long productId) {

        ResponseEntity<ProductResponseDto> response =
                restTemplate.getForEntity(
                        productServiceUrl + productId,
                        ProductResponseDto.class
                );

        ProductResponseDto product = response.getBody();

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        return product;
    }

    // 3. Decrease Product Stock
    private void decreaseProductStock(
            Long productId,
            Long quantity) {

        String url = productServiceUrl
                + productId
                + "/decrease-stock?quantity="
                + quantity;

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        url,
                        null,
                        String.class
                );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException(
                    "Product stock update failed"
            );
        }
    }

    // 4. Create Razorpay Payment Order
    public CreatePaymentResponseDto createPayment(
            CreatePaymentRequestDto request,
            String token) {

        if (request == null
                || request.getProductId() == null
                || request.getProductId() <= 0) {

            throw new RuntimeException("Invalid product ID");
        }

        if (request.getQuantity() == null
                || request.getQuantity() <= 0) {

            throw new RuntimeException("Invalid quantity");
        }

        if (request.getAddress() == null
                || request.getAddress().isBlank()) {

            throw new RuntimeException("Address is required");
        }

        UserResponseDto user = getUserDetails(token);

        ProductResponseDto product =
                getProductDetails(request.getProductId());

        Long price;
        Long availableStock;

        try {
            price = Long.parseLong(product.getPrice());
            availableStock = Long.parseLong(product.getStock());
        } catch (Exception e) {
            throw new RuntimeException(
                    "Invalid product price or stock"
            );
        }

        if (price <= 0) {
            throw new RuntimeException("Invalid product price");
        }

        if (availableStock < request.getQuantity()) {
            throw new RuntimeException(
                    "Insufficient product stock"
            );
        }

        Long totalAmount;
        Long amountInPaise;

        try {
            totalAmount = Math.multiplyExact(
                    price,
                    request.getQuantity()
            );

            amountInPaise = Math.multiplyExact(
                    totalAmount,
                    100L
            );

        } catch (ArithmeticException e) {
            throw new RuntimeException(
                    "Payment amount is too large"
            );
        }

        String receipt = "nursery_" +
                UUID.randomUUID().toString()
                        .replace("-", "")
                        .substring(0, 20);

        Map<String, String> notes = Map.of(
                "userId", String.valueOf(user.getId()),
                "productId", String.valueOf(product.getId()),
                "quantity", String.valueOf(request.getQuantity())
        );

        Map<String, Object> razorpayResponse =
                razorpayService.createRazorpayOrder(
                        amountInPaise,
                        receipt,
                        notes
                );

        String razorpayOrderId =
                String.valueOf(razorpayResponse.get("id"));

        PaymentAttempt attempt = new PaymentAttempt();

        attempt.setRazorpayOrderId(razorpayOrderId);
        attempt.setProductId(product.getId());
        attempt.setUserId(user.getId());

        attempt.setUserName(user.getName());
        attempt.setAddress(request.getAddress());
        attempt.setProductName(product.getName());

        attempt.setPrice(price);
        attempt.setQuantity(request.getQuantity());
        attempt.setTotalAmount(totalAmount);

        attempt.setPaymentStatus("PENDING");

        paymentAttemptRepo.save(attempt);

        return new CreatePaymentResponseDto(
                razorpayOrderId,
                amountInPaise,
                "INR",
                razorpayService.getKeyId()
        );
    }

    // 5. Verify Razorpay Payment
    @Transactional
    public String verifyPayment(
            VerifyPaymentRequestDto request,
            String token) {

        if (request == null) {
            throw new RuntimeException(
                    "Payment verification details are missing"
            );
        }

        String razorpayOrderId = request.getRazorpayOrderId();
        String paymentId = request.getRazorpayPaymentId();
        String signature = request.getRazorpaySignature();

        if (razorpayOrderId == null || razorpayOrderId.isBlank()
                || paymentId == null || paymentId.isBlank()
                || signature == null || signature.isBlank()) {

            throw new RuntimeException(
                    "Payment verification details are missing"
            );
        }

        PaymentAttempt attempt =
                paymentAttemptRepo
                        .findByRazorpayOrderId(razorpayOrderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Payment attempt not found"
                                )
                        );

        UserResponseDto user = getUserDetails(token);

        if (!attempt.getUserId().equals(user.getId())) {
            throw new RuntimeException(
                    "You are not authorized to verify this payment"
            );
        }

        if ("SUCCESS".equals(attempt.getPaymentStatus())) {
            return "Order already placed successfully";
        }

        if (orderRepo.existsByPaymentId(paymentId)) {
            return "This payment has already been used";
        }

        // Verify Payment Signature
        boolean signatureValid =
                razorpayService.verifyPaymentSignature(
                        attempt.getRazorpayOrderId(),
                        paymentId,
                        signature
                );

        if (!signatureValid) {
            throw new RuntimeException(
                    "Invalid Razorpay payment signature"
            );
        }

        // Fetch Actual Payment Details
        Map<String, Object> paymentDetails =
                razorpayService.fetchPaymentDetails(paymentId);

        String actualOrderId =
                String.valueOf(paymentDetails.get("order_id"));

        String paymentStatus =
                String.valueOf(paymentDetails.get("status"));

        String currency =
                String.valueOf(paymentDetails.get("currency"));

        Object actualAmountObject =
                paymentDetails.get("amount");

        if (!(actualAmountObject instanceof Number)) {
            throw new RuntimeException("Invalid payment amount");
        }

        long actualAmount =
                ((Number) actualAmountObject).longValue();

        long expectedAmount;

        try {
            expectedAmount = Math.multiplyExact(
                    attempt.getTotalAmount(),
                    100L
            );
        } catch (ArithmeticException e) {
            throw new RuntimeException(
                    "Invalid expected payment amount"
            );
        }

        if (!attempt.getRazorpayOrderId().equals(actualOrderId)) {
            throw new RuntimeException(
                    "Razorpay Order ID does not match"
            );
        }

        if (!"captured".equals(paymentStatus)) {
            throw new RuntimeException(
                    "Payment is not captured"
            );
        }

        if (actualAmount != expectedAmount) {
            throw new RuntimeException(
                    "Payment amount does not match"
            );
        }

        if (!"INR".equals(currency)) {
            throw new RuntimeException(
                    "Invalid payment currency"
            );
        }

        // Payment successful. Decrease stock.
        decreaseProductStock(
                attempt.getProductId(),
                attempt.getQuantity()
        );

        // Save Order
        Order order = new Order();

        order.setUserId(attempt.getUserId());
        order.setUserName(attempt.getUserName());
        order.setAddress(attempt.getAddress());

        order.setProductId(attempt.getProductId());
        order.setProductName(attempt.getProductName());

        order.setPrice(attempt.getPrice());
        order.setQuantity(attempt.getQuantity());
        order.setTotalAmount(attempt.getTotalAmount());

        order.setRazorpayOrderId(attempt.getRazorpayOrderId());
        order.setPaymentId(paymentId);
        order.setPaymentStatus("SUCCESS");

        orderRepo.save(order);

        // Update Payment Attempt
        attempt.setPaymentStatus("SUCCESS");
        paymentAttemptRepo.save(attempt);

        return "Payment successful and order placed successfully";
    }
}
