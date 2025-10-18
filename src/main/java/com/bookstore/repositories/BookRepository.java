package com.bookstore.repositories;

import com.bookstore.models.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public interface BookRepository
    extends JpaRepository<Book, Integer>, JpaSpecificationExecutor<Book> {
  boolean existsByIsbn(String isbn);
}
