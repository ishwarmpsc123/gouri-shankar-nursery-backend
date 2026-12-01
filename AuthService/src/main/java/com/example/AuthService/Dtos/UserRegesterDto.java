package com.example.AuthService.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserRegesterDto {
    private String email;
    private String password;
    private String name;
    private String address;
    private String mobile;
}
