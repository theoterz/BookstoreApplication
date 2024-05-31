package com.bookstore.repositories;

import com.bookstore.models.entities.CartItem;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Transactional
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    List<CartItem> findByCartUserUserId(Integer userId);
    List<CartItem> findByCartCartId(Integer cartId);
    boolean existsByCartCartIdAndBookBookId(Integer bookId, Integer cartId);
}
