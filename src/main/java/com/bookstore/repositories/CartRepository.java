package com.bookstore.repositories;

import com.bookstore.models.entities.Cart;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Transactional
public interface CartRepository extends JpaRepository<Cart, Integer> {
    Optional<Cart> findByUserUsername(String username);
    boolean existsByUserUserId(Integer userId);
}
