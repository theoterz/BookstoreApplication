package com.bookstore.repositories;

import com.bookstore.models.entities.CartItem;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

@Transactional
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
}
