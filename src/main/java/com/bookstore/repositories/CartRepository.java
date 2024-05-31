package com.bookstore.repositories;

import com.bookstore.models.entities.Cart;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

@Transactional
public interface CartRepository extends JpaRepository<Cart, Integer> {
    Cart findByUserUserId(Integer userId);
    boolean existsByUserUserId(Integer userId);
}
