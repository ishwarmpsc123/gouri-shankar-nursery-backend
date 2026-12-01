package com.example.Order.dtos;

import lombok.Data;

@Data
public class ProductResponseDto {

    private Long id;
    private String name;
    private String description;
    private String image;
    private String price;
    private String product;
    private String stock;
    private String category;
    private String discount;
    private String tipInfo;
}