package com.example.AuthService.Dtos;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserUpdateDto {

    private String name;
    private String email;
    private String address;
    private String status;
    private String mobile;
    private String image;
}