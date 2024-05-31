package com.bookstore.repositories;

import com.bookstore.models.entities.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

@Transactional
public interface UserRepository extends JpaRepository<User, Integer> {
    boolean existsByEmail(String email);
}
