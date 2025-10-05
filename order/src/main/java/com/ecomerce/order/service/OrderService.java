package com.ecomerce.order.service;


import com.ecomerce.order.dto.OrderItemDto;
import com.ecomerce.order.dto.OrderResponseDto;
import com.ecomerce.order.model.CartItemEntity;
import com.ecomerce.order.model.OrderEntity;
import com.ecomerce.order.model.OrderItem;
import com.ecomerce.order.model.OrderStatus;
import com.ecomerce.order.repository.OrderItemRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderItemRepository orderItemRepository;
    private final CartItemService cartItemService;

    public OrderService(OrderItemRepository orderItemRepository, CartItemService cartItemService) {
        this.orderItemRepository = orderItemRepository;
        this.cartItemService = cartItemService;
    }


    @Transactional
    public Optional<OrderResponseDto> createOrder(String userId) {

        List<CartItemEntity> cartItemList = cartItemService.fetchCart(userId);

        if (cartItemList.isEmpty()) {
            throw new IllegalArgumentException("Cart item is empty");

        }

        BigDecimal totalPrice = BigDecimal.valueOf(0);
        for (CartItemEntity cartItem : cartItemList) {
            totalPrice = totalPrice.add(cartItem.getPrice());
        }
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setUserId(userId);
        orderEntity.setTotalAmount(totalPrice);
        orderEntity.setStatus(OrderStatus.CONFIRMED);

        List<OrderItem> orderItemList = new ArrayList<>();

        for (CartItemEntity cartItem : cartItemList) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setPrice(cartItem.getPrice().multiply( new BigDecimal(cartItem.getStockQuantity())));
            orderItem.setQuantity(cartItem.getStockQuantity());
            orderItem.setOrder(orderEntity);
            orderItemList.add(orderItem);
        }

        orderEntity.setItems(orderItemList);
        OrderEntity savedOrder = orderItemRepository.save(orderEntity);
        OrderEntity freshOrder = orderItemRepository.findById(savedOrder.getId()).orElse(savedOrder);

        cartItemService.clearCart(userId);
        return Optional.ofNullable(mapOrderItemDtoToOrderResponseDto(freshOrder));
    }

    // mapping orderItemdto to OrderItem
    public OrderItemDto mapOrderItemToOrderItemDto(OrderItem orderItem) {
        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setId(orderItem.getId());
        itemDto.setProductId(orderItem.getProductId());
        itemDto.setPrice(orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity())));
        return itemDto;
    }

    public OrderResponseDto mapOrderItemDtoToOrderResponseDto(OrderEntity entity) {
        List<OrderItemDto> itemDtos = new ArrayList<>();
        for (OrderItem orderItem : entity.getItems()) {
            OrderItemDto orderItemDto = mapOrderItemToOrderItemDto(orderItem);
            itemDtos.add(orderItemDto);
        }

        OrderResponseDto responseDto = new OrderResponseDto();
        responseDto.setId(entity.getId());
        responseDto.setTotalAmount(entity.getTotalAmount());
        responseDto.setStatus(entity.getStatus());
        responseDto.setItems(itemDtos);
        responseDto.setCreatedAt(entity.getCreationTime());
        return responseDto;
    }

}
