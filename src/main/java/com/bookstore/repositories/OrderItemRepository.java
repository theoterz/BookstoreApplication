package com.bookstore.repositories;

import com.bookstore.models.entities.OrderItem;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

@Transactional
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
}
