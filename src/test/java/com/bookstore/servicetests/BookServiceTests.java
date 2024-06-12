package com.bookstore.servicetests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.repositories.BookRepository;
import com.bookstore.services.implementations.BookService;
import com.bookstore.services.implementations.GenreService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class BookServiceTests {

    @Autowired
    BookService bookService;

    @MockBean
    GenreService genreService;
    @MockBean
    BookRepository repository;

    @Test
    @DisplayName("Get Book By Id - SUCCESS")
    void getBookByIdSuccess() {

        Optional<Book> mockBook = Optional.of(new Book(1, "Book Title", "Book Author",
                "Description", 9.99, true, new Genre(1, "Fantasy"),
                "9780452278905", LocalDate.of(1996, 1, 1), null));

        doReturn(mockBook).when(repository).findById(1);

        Book returnedBook = bookService.getBookById(1);

        assertEquals(returnedBook, mockBook.get(), "Books should be the same");
    }

    @Test
    @DisplayName("Get Book By Id - FAILURE")
    void getBookByIdFailure() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                bookService.getBookById(1));
    }

    @Test
    @DisplayName("Get BookDTO By Id - SUCCESS")
    void getBookDTOByIdSuccess() {

        Optional<Book> mockBook = Optional.of(new Book(1, "Book Title", "Book Author",
                "Description", 9.99, true, new Genre(1, "Fantasy"),
                "9780452278905", LocalDate.of(1996, 1, 1), null));

        BookResponseDTO mockBookDTO = new BookResponseDTO(1, "Book Title", "Book Author",
                "Description", 9.99, true, "Fantasy");

        doReturn(mockBook).when(repository).findById(1);

        BookResponseDTO returnedBook = bookService.getBookDTOById(1);

        assertEquals(returnedBook, mockBookDTO, "Books should be the same");
    }

    @Test
    @DisplayName("Get BookDTO By Id - FAILURE")
    void getBookDTOByIdFailure() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                bookService.getBookDTOById(1));
    }

    @Test
    @DisplayName("Create Book - SUCCESS")
    void createBookSuccess() throws DuplicateEntityException {

        BookRequestDTO postBook = new BookRequestDTO(null ,"Book Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        Book savedBook = new Book(1, "Book Title", "Book Author",
                "Description", 12.99, true, null,
                "9780452278905", LocalDate.of(1996, 1, 1), null);

        Genre mockGenre = new Genre(1, "Fantasy");

        doReturn(savedBook).when(repository).save(any());
        doReturn(mockGenre).when(genreService).getGenreById(1);

        BookRequestDTO returnedBook = bookService.createBook(postBook);

        assertNotNull(returnedBook, "The saved book should not be null");
        //Compare the isbn value, since it's a unique field
        assertEquals(postBook.getIsbn(), returnedBook.getIsbn(), "The isbn values should be the same");
    }

    @Test
    @DisplayName("Create Book - DUPLICATE ERROR")
    void createBookDuplicate() {

        BookRequestDTO postBook = new BookRequestDTO(null ,"Book Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        doReturn(true).when(repository).existsByIsbn("9780452278905");

        assertThrows(DuplicateEntityException.class, () ->
                bookService.createBook(postBook));
    }

    @Test
    @DisplayName("Create Book - GENRE NOT FOUND")
    void createBookGenreNotFound() {

        BookRequestDTO postBook = new BookRequestDTO(null ,"Book Title", "Book Author",
                "Description", 12.99, true, 100, "9780452278905",
                LocalDate.of(1996,1,1), null);

        doThrow(NoSuchElementException.class).when(genreService).getGenreById(100);

        assertThrows(NoSuchElementException.class, () ->
                bookService.createBook(postBook));
    }

    @Test
    @DisplayName("Update Book - SUCCESS")
    void updateBookSuccess() {

        BookRequestDTO putBook = new BookRequestDTO(1 ,"Another Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        Optional<Book> fetchedBook = Optional.of(new Book(1, "Book Title", "Book Author",
                "Description", 12.99, true, null,
                "9780452278905", LocalDate.of(1996, 1, 1), null));

        Genre mockGenre = new Genre(1, "Fantasy");

        doReturn(fetchedBook).when(repository).findById(1);
        doReturn(mockGenre).when(genreService).getGenreById(1);

        BookRequestDTO returnedBook = bookService.updateBook(putBook);

        assertEquals(putBook, returnedBook);
    }

    @Test
    @DisplayName("Update Book - NOT FOUND")
    void updateBookNotFound() {

        BookRequestDTO putBook = new BookRequestDTO(1 ,"Another Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                bookService.updateBook(putBook));
    }

    //Since the delete method is void and the deletion is always successful when the book exist, the successful execution is not tested
    @Test
    @DisplayName("Delete Book - NOT FOUND")
    void deleteBookNotFound() {
        doThrow(NoSuchElementException.class).when(repository).existsById(1);
        assertThrows(NoSuchElementException.class, () ->
                bookService.deleteBook(1));
    }
}
