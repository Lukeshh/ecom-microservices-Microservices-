package com.ecomerce.order.client;

import com.ecomerce.order.dto.ProductResponseDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface ProductServiceClient {
    @GetExchange("/api/product/{id}")
    ProductResponseDto getProductDetails(@PathVariable String id);
}
