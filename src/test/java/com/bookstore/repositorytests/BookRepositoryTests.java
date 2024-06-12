package com.bookstore.repositorytests;

import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.repositories.BookRepository;
import com.bookstore.repositories.GenreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookRepositoryTests {

    @Autowired
    GenreRepository genreRepository;
    @Autowired
    BookRepository bookRepository;

    @BeforeEach
    public void setUpDatabase() {

        Genre genre = new Genre(null, "Crime");

        Genre savedGenre = genreRepository.save(genre);

        Book book = new Book(null, "Book Title", "Book Author",
                "Description", 9.99, true, savedGenre,
                "9780452278933", LocalDate.of(1996, 1, 1), null);

        bookRepository.save(book);
    }

    @Test
    @DisplayName("Book Exists By Isbn - SUCCESS")
    void existsByIsbnSuccess() {

        boolean result = bookRepository.existsByIsbn("9780452278933");

        assertTrue(result);
    }

    @Test
    @DisplayName("Book Exists By Isbn - FAILURE")
    void existsByIsbnFailure() {

        boolean result = bookRepository.existsByIsbn("9780452278932");

        assertFalse(result);
    }
}
