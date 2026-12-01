package com.example.SeedsService.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class AddSeedDto {
    private String name;
    private String description;
    private String image;
    private String price;
    private String discount;
    private String category;
}
