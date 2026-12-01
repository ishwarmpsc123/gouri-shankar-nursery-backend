
package com.example.Order.controllers;

import com.example.Order.dtos.OrderRequestDto;
import com.example.Order.services.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/add")
    public String addOrder(
            @RequestBody OrderRequestDto orderRequestDto,
            @RequestHeader("Authorization") String token) {

        return orderService.addOrder(orderRequestDto, token);
    }
}
