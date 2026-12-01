package com.example.AuthService.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserResponseDto {

    private Long id;
    private String email;
    private String name;
    private String address;
    private String role;
    private String status;
    private String mobile;
    private String image;
}
