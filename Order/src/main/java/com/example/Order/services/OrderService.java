
package com.example.Order.services;

import com.example.Order.entities.Order;
import com.example.Order.repositories.OrderRepo;
import com.example.Order.dtos.OrderRequestDto;
import com.example.Order.dtos.UserResponseDto;
import com.example.Order.dtos.ProductResponseDto;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderService {

    private final OrderRepo orderRepo;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepo orderRepo,
                        RestTemplate restTemplate) {

        this.orderRepo = orderRepo;
        this.restTemplate = restTemplate;
    }

    public String addOrder(OrderRequestDto orderRequestDto, String token) {

        // 1. Create Headers
        HttpHeaders headers = new HttpHeaders();

        headers.set("Authorization", token);

        // 2. Create HttpEntity
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // 3. Call AuthService
        ResponseEntity<UserResponseDto> response =
                restTemplate.exchange(
                        "http://localhost:8063/auth/me",
                        HttpMethod.GET,
                        entity,
                        UserResponseDto.class
                );

        // 4. Get User Details
        UserResponseDto user = response.getBody();

        if (user == null) {
            throw new RuntimeException("User details not found");
        }

        // 5. Get Product ID
        Long productId = orderRequestDto.getProductId();

        // 6. Call ProductService
        ResponseEntity<ProductResponseDto> productResponse =
                restTemplate.getForEntity(
                        "http://localhost:8062/product/" + productId,
                        ProductResponseDto.class
                );

        // 7. Get Product Details
        ProductResponseDto product = productResponse.getBody();

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        // 8. Create Order Object
        Order order = new Order();

        order.setUserId(user.getId());
        order.setUserName(user.getName());
        order.setAddress(user.getAddress());

        order.setProductId(product.getId());
        order.setProductName(product.getName());

        order.setQuantity(orderRequestDto.getQuantity());

        // 9. Calculate Price
        Long price = Long.parseLong(product.getPrice());

        Long totalAmount = price * orderRequestDto.getQuantity();

        order.setPrice(price);
        order.setTotalAmount(totalAmount);

        // 10. Save Order
        orderRepo.save(order);

        return "Order added successfully";
    }
}
