package com.bookstore.repositories;

import com.bookstore.models.entities.Order;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface OrderRepository extends JpaRepository<Order, Integer> {
    Page<Order> findByUserUsername(Pageable pageable, String username);
}
