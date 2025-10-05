package com.ecomerce.order.service;


import com.ecomerce.order.client.ProductServiceClient;
import com.ecomerce.order.client.UserServiceClient;
import com.ecomerce.order.dto.CartItemDtoRequest;
import com.ecomerce.order.dto.ProductResponseDto;
import com.ecomerce.order.dto.UserDtoResponse;
import com.ecomerce.order.model.CartItemEntity;
import com.ecomerce.order.repository.CartItemRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Service
public class CartItemService {
    private static final Logger log = LoggerFactory.getLogger(CartItemService.class);
    private final ProductServiceClient productServiceClient;
    private final CartItemRepository cartItemRepository;
    private final UserServiceClient userServiceClient;

    public CartItemService(ProductServiceClient productServiceClient, CartItemRepository cartItemRepository, UserServiceClient userServiceClient) {
        this.productServiceClient = productServiceClient;
        this.cartItemRepository = cartItemRepository;
        this.userServiceClient = userServiceClient;
    }


    @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallback")
    public boolean addToCart(String userId, CartItemDtoRequest request) {
        ProductResponseDto productResponse = productServiceClient.getProductDetails(request.getProductId());
        if (productResponse == null) {
            return false;
        }
        if (productResponse.getStockQuantity() < request.getStockQuantity()) {
            log.error("Product quantity is less");
            return false;
        }

        UserDtoResponse userDtoResponse = userServiceClient.getUserDetails(userId);
        if (userDtoResponse == null) {
            return false;
        }


        // check if the  item already exist if exist then  update
        CartItemEntity existingEntity = new CartItemEntity();
        existingEntity = cartItemRepository.findByUserIdAndProductId(String.valueOf(userDtoResponse.getId()), request.getProductId());
        if (existingEntity != null) {
            existingEntity.setStockQuantity(existingEntity.getStockQuantity() + request.getStockQuantity());
            existingEntity.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(existingEntity);
        }
        CartItemEntity cartItem = new CartItemEntity();
        cartItem.setPrice(BigDecimal.valueOf(request.getStockQuantity()).multiply(productResponse.getPrice()));
        cartItem.setUserId(String.valueOf(userDtoResponse.getId()));
        cartItem.setStockQuantity(request.getStockQuantity());
        cartItem.setProductId(request.getProductId());
        cartItemRepository.save(cartItem);
        return true;
    }

    public boolean addToCartFallback(String userId, CartItemDtoRequest request, Exception e) {
        e.printStackTrace();
        System.out.println("FALLBACK CALLED");
        return false;
    }

    @Transactional
    public boolean deleteItemFromCart(String productId, String userId) {

        CartItemEntity cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (cartItem != null) {
            cartItemRepository.delete(cartItem);
            return true;
        }
        return false;
    }


    public List<CartItemEntity> fetchCart(String userId) {

        return cartItemRepository.findByUserId(userId);


    }


    public void clearCart(String userId) {
        UserDtoResponse userDtoResponse = userServiceClient.getUserDetails(userId);
        cartItemRepository.deleteByUserId(userDtoResponse.getId());
    }

    public List<CartItemEntity> getCartItemList() {
        List<CartItemEntity> cartItem = cartItemRepository.findAll();
        return cartItem;
    }
}
