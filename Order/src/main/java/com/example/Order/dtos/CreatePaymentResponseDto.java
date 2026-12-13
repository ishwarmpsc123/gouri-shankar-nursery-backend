
package com.example.Order.dtos;

import lombok.Data;

@Data
public class CreatePaymentResponseDto {

    private String razorpayOrderId;

    private Long amount;

    private String currency;

    private String keyId;

    public CreatePaymentResponseDto(
            String razorpayOrderId,
            Long amount,
            String currency,
            String keyId) {

        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.currency = currency;
        this.keyId = keyId;
    }
}
