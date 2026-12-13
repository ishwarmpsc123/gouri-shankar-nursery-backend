
package com.example.Order.services;

import com.example.Order.configs.RazorpayConfig;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Service
public class RazorpayService {

    private final RestTemplate restTemplate;
    private final RazorpayConfig razorpayConfig;

    private static final String RAZORPAY_ORDER_URL =
            "https://api.razorpay.com/v1/orders";

    private static final String RAZORPAY_PAYMENT_URL =
            "https://api.razorpay.com/v1/payments/";

    public RazorpayService(
            RestTemplate restTemplate,
            RazorpayConfig razorpayConfig) {

        this.restTemplate = restTemplate;
        this.razorpayConfig = razorpayConfig;
    }

    // Get Razorpay Authentication Headers
    private HttpHeaders getHeaders() {

        String keyId = razorpayConfig.getKeyId();
        String keySecret = razorpayConfig.getKeySecret();

        if (keyId == null || keyId.isBlank()
                || keySecret == null || keySecret.isBlank()) {

            throw new RuntimeException(
                    "Razorpay API Keys are not configured"
            );
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(keyId, keySecret);
        headers.setContentType(MediaType.APPLICATION_JSON);

        return headers;
    }

    // 1. Create Razorpay Order
    public Map<String, Object> createRazorpayOrder(
            Long amount,
            String receipt,
            Map<String, String> notes) {

        if (amount == null || amount <= 0) {
            throw new RuntimeException("Invalid payment amount");
        }

        if (receipt == null || receipt.isBlank()) {
            throw new RuntimeException("Receipt is required");
        }

        Map<String, Object> requestBody = Map.of(
                "amount", amount,
                "currency", "INR",
                "receipt", receipt,
                "notes", notes
        );

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, getHeaders());

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        RAZORPAY_ORDER_URL,
                        HttpMethod.POST,
                        request,
                        Map.class
                );

        if (response.getBody() == null
                || response.getBody().get("id") == null) {

            throw new RuntimeException(
                    "Razorpay Order creation failed"
            );
        }

        return response.getBody();
    }

    // 2. Verify Payment Signature
    public boolean verifyPaymentSignature(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature) {

        try {

            String keySecret = razorpayConfig.getKeySecret();

            if (keySecret == null || keySecret.isBlank()
                    || razorpayOrderId == null
                    || razorpayPaymentId == null
                    || razorpaySignature == null
                    || razorpaySignature.isBlank()) {

                return false;
            }

            String payload =
                    razorpayOrderId + "|" + razorpayPaymentId;

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKeySpec =
                    new SecretKeySpec(
                            keySecret.getBytes(StandardCharsets.UTF_8),
                            "HmacSHA256"
                    );

            mac.init(secretKeySpec);

            byte[] expectedSignature =
                    mac.doFinal(
                            payload.getBytes(StandardCharsets.UTF_8)
                    );

            byte[] receivedSignature =
                    HexFormat.of().parseHex(razorpaySignature);

            return MessageDigest.isEqual(
                    expectedSignature,
                    receivedSignature
            );

        } catch (Exception e) {
            return false;
        }
    }

    // 3. Fetch Actual Payment Details
    public Map<String, Object> fetchPaymentDetails(
            String paymentId) {

        if (paymentId == null || paymentId.isBlank()) {
            throw new RuntimeException("Payment ID is required");
        }

        HttpEntity<Void> request =
                new HttpEntity<>(getHeaders());

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        RAZORPAY_PAYMENT_URL + paymentId,
                        HttpMethod.GET,
                        request,
                        Map.class
                );

        if (response.getBody() == null) {
            throw new RuntimeException(
                    "Payment details not found"
            );
        }

        return response.getBody();
    }

    // 4. Refund Payment
    public Map<String, Object> refundPayment(
            String paymentId,
            Long amountInPaise) {

        if (paymentId == null || paymentId.isBlank()) {
            throw new RuntimeException("Payment ID is required");
        }

        if (amountInPaise == null || amountInPaise <= 0) {
            throw new RuntimeException("Invalid refund amount");
        }

        Map<String, Object> requestBody = Map.of(
                "amount", amountInPaise
        );

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, getHeaders());

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        RAZORPAY_PAYMENT_URL + paymentId + "/refund",
                        HttpMethod.POST,
                        request,
                        Map.class
                );

        if (response.getBody() == null
                || response.getBody().get("id") == null) {

            throw new RuntimeException(
                    "Refund request failed"
            );
        }

        return response.getBody();
    }

    // 5. Get Razorpay Key ID for Frontend
    public String getKeyId() {
        return razorpayConfig.getKeyId();
    }
}
