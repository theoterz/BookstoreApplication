package com.bookstore.repositories;

import com.bookstore.models.entities.Book;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

@Transactional
public interface BookRepository extends JpaRepository<Book, Integer> {
}
