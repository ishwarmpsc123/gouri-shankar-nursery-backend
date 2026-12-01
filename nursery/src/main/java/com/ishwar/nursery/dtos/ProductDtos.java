package com.ishwar.nursery.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDtos {
    private String name;
    private String description;
    private String image;
    private String price;
    private String discount;
    private String product;
    private String category;
    private String stock;
    private String tipInfo;
    private String dcategory;

}
