package com.bookstore.repositories;

import com.bookstore.models.entities.Cart;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Transactional
public interface CartRepository extends JpaRepository<Cart, Integer> {
    List<Cart> findByUserUserId(Integer userId);
}
