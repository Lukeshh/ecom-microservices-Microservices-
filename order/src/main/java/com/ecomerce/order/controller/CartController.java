package com.ecomerce.order.controller;


import com.ecomerce.order.dto.CartItemDtoRequest;
import com.ecomerce.order.model.CartItemEntity;
import com.ecomerce.order.service.CartItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartItemService cartItemService;
    public CartController( CartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

@PostMapping
    public ResponseEntity<String> addTocart(@RequestHeader("X-User-ID") String userId , @RequestBody CartItemDtoRequest cartItemDtoRequest) {
    if (!cartItemService.addToCart(userId, cartItemDtoRequest)) {
        return ResponseEntity.badRequest().body("Product of stock or User not found");
    }
    return ResponseEntity.status(HttpStatus.CREATED).build();

}
@GetMapping("/list")
public ResponseEntity<List<CartItemEntity>> checkCartItemList(){
        return  new ResponseEntity<>(cartItemService.getCartItemList(), HttpStatus.OK);
}

@DeleteMapping("/items/{productId}")
    public ResponseEntity<Boolean> removeFromCart( @RequestHeader("X-User-Id")   String userId , @PathVariable Long productId){
         boolean deleted = cartItemService.deleteItemFromCart( String.valueOf(productId), userId);
          return deleted ? ResponseEntity.noContent().build(): ResponseEntity.notFound().build();
}
@GetMapping
    public ResponseEntity<List<CartItemEntity>> fetchCartItems(@RequestHeader("X-User-Id")String userId)
{
    return  new ResponseEntity<>(cartItemService.fetchCart(userId),HttpStatus.OK);
}
}