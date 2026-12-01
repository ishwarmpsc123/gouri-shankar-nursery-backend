package com.example.SeedsService.seeds;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "seeds")
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seeds {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;
    private String description;
    private String category;
    private String image;
    private String price;
    private String discount;
    private String product;
    private Long stock;
}
