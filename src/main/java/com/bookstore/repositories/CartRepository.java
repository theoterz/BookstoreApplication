package com.bookstore.repositories;

import com.bookstore.models.entities.Cart;
import jakarta.transaction.Transactional;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface CartRepository extends JpaRepository<Cart, Integer> {
  Optional<Cart> findByUserUserId(Integer userId);

  boolean existsByUserUserId(Integer userId);
}
