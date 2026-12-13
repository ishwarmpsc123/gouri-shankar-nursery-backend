
package com.example.Order.dtos;

import lombok.Data;

@Data
public class VerifyPaymentRequestDto {

    private Long productId;

    private Long quantity;

    private String address;

    private String razorpayOrderId;

    private String razorpayPaymentId;

    private String razorpaySignature;
}
