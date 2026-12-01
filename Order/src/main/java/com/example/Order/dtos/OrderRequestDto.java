package com.example.Order.dtos;

import lombok.Data;

@Data
public class OrderRequestDto {

    private Long productId;

    private Long quantity;
}