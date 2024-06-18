package com.bookstore.repositorytests;

import com.bookstore.repositories.BookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Sql("/test-data.sql")
class BookRepositoryTests {

    @Autowired
    BookRepository bookRepository;

    @Test
    @DisplayName("Book Exists By Isbn - SUCCESS")
    void existsByIsbnSuccess() {

        boolean result = bookRepository.existsByIsbn("9780452278905");

        assertTrue(result);
    }

    @Test
    @DisplayName("Book Exists By Isbn - FAILURE")
    void existsByIsbnFailure() {

        boolean result = bookRepository.existsByIsbn("9780452278932");

        assertFalse(result);
    }
}
