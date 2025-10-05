package com.ecomerce.order.repository;



import com.ecomerce.order.model.CartItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface CartItemRepository extends JpaRepository<CartItemEntity,Long> {
CartItemEntity findByUserIdAndProductId(String userId , String productId);
    List<CartItemEntity> findByUserId(String userId );

    void deleteByUserId(String userId);
}
