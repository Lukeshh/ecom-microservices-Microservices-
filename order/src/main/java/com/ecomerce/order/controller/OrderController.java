package com.ecomerce.order.controller;


import com.ecomerce.order.dto.OrderResponseDto;
import com.ecomerce.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Optional<OrderResponseDto>> createOrder(@RequestHeader("X-User-Id") String userId ){
        return new ResponseEntity<>(orderService.createOrder(userId), HttpStatus.CREATED);
    }
}
