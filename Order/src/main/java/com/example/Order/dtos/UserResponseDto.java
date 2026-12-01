package com.example.Order.dtos;

import lombok.Data;

@Data
public class UserResponseDto {

    private Long id;
    private String email;
    private String name;
    private String address;
    private String role;
    private String status;
}