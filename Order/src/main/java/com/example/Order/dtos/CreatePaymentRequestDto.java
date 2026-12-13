
package com.example.Order.dtos;

import lombok.Data;

@Data
public class CreatePaymentRequestDto {

    private Long productId;

    private Long quantity;

    private String address;
}
