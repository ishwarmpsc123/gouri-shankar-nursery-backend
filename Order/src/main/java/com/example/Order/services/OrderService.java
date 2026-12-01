
package com.example.Order.services;

import com.example.Order.entities.Order;
import com.example.Order.repositories.OrderRepo;
import com.example.Order.dtos.OrderRequestDto;
import com.example.Order.dtos.UserResponseDto;
import com.example.Order.dtos.ProductResponseDto;

import org.springframework.beans.factory.annotation.Value;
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

    private final String authServiceUrl;
    private final String productServiceUrl;

    public OrderService(
            OrderRepo orderRepo,
            RestTemplate restTemplate,
            @Value("${AUTH_SERVICE_URL:http://localhost:8063/auth/me}") String authServiceUrl,
            @Value("${PRODUCT_SERVICE_URL:http://localhost:8062/product/}") String productServiceUrl) {

        this.orderRepo = orderRepo;
        this.restTemplate = restTemplate;
        this.authServiceUrl = authServiceUrl;
        this.productServiceUrl = productServiceUrl;
    }

    public String addOrder(OrderRequestDto orderRequestDto, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Auth Service
        ResponseEntity<UserResponseDto> response =
                restTemplate.exchange(
                        authServiceUrl,
                        HttpMethod.GET,
                        entity,
                        UserResponseDto.class
                );

        UserResponseDto user = response.getBody();

        if (user == null) {
            throw new RuntimeException("User details not found");
        }

        // Product Service
        Long productId = orderRequestDto.getProductId();

        ResponseEntity<ProductResponseDto> productResponse =
                restTemplate.getForEntity(
                        productServiceUrl + productId,
                        ProductResponseDto.class
                );

        ProductResponseDto product = productResponse.getBody();

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        // Create Order
        Order order = new Order();

        order.setUserId(user.getId());
        order.setUserName(user.getName());
        order.setAddress(user.getAddress());

        order.setProductId(product.getId());
        order.setProductName(product.getName());

        order.setQuantity(orderRequestDto.getQuantity());

        Long price = Long.parseLong(product.getPrice());
        Long totalAmount = price * orderRequestDto.getQuantity();

        order.setPrice(price);
        order.setTotalAmount(totalAmount);

        orderRepo.save(order);

        return "Order added successfully";
    }
}
