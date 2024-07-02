package com.bookstore.servicetests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.models.modelmappers.BookMapper;
import com.bookstore.repositories.BookRepository;
import com.bookstore.services.implementations.BookService;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.IGenreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class BookServiceTests {

    private IBookService sut;

    @MockBean
    private IGenreService genreService;

    @MockBean
    private BookRepository repository;

    @Autowired
    private BookMapper bookMapper;

    private Book book;
    private Genre genre;
    private BookRequestDTO bookDTO;
    private BookRequestDTO postBook;
    private final List<Book> books = new ArrayList<>();

    @BeforeEach
    void setUp() {

        this.sut = new BookService(bookMapper,repository, genreService);

        genre = Genre
                .builder()
                .genreId(1)
                .name("Fantasy")
                .build();

        book = Book
                .builder()
                .bookId(1)
                .title("Book Title")
                .author("Book Author")
                .description("Description")
                .price(9.99)
                .availability(true)
                .genre(genre)
                .isbn("9780452278905")
                .publicationYear(LocalDate.of(1996, 1, 1))
                .build();

        postBook = BookRequestDTO
                .builder()
                .title("Book Title")
                .author("Book Author")
                .description("Description")
                .price(9.99)
                .availability(true)
                .genreId(genre.getGenreId())
                .isbn("9780452278905")
                .publicationYear(LocalDate.of(1996, 1, 1))
                .build();

        bookDTO = bookMapper.bookToBookRequestDTO(book);

        books.add(book);
    }

    @Test
    @DisplayName("Get All BookDTOs")
    void getAllBookDTOs() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> page = new PageImpl<>(books, pageable, pageable.getPageSize());

        doReturn(page).when(repository).findAll(ArgumentMatchers.<Specification<Book>>any(), any(Pageable.class));

        var fetchedPage = sut.getAllBooks("title", "author",
                "fantasy", 0.00, 10.00, pageable);

        assertTrue(fetchedPage.hasContent());
    }

    @Test
    @DisplayName("Get Book By Id - SUCCESS")
    void getBookByIdSuccess() {

        doReturn(Optional.of(book)).when(repository).findById(anyInt());

        Book returnedBook = sut.getBookById(book.getBookId());

        assertEquals(returnedBook,book);
        verify(repository).findById(book.getBookId());
    }

    @Test
    @DisplayName("Get Book By Id - FAILURE")
    void getBookByIdThrowsNotSuchElementException() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                sut.getBookById(1), ErrorMessages.BOOK_NOT_FOUND);
    }

    @Test
    @DisplayName("Get BookDTO By Id - SUCCESS")
    void getBookDTOByIdSuccess() {

        BookResponseDTO expectedBookDTO = new BookResponseDTO(book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getDescription(),
                book.getPrice(),
                book.isAvailability(),
                book.getGenre().getName());

        doReturn(Optional.of(book)).when(repository).findById(anyInt());

        BookResponseDTO returnedBook = sut.getBookDTOById(book.getBookId());

        assertEquals(returnedBook, expectedBookDTO);
        verify(repository).findById(book.getBookId());
    }

    @Test
    @DisplayName("Get BookDTO By Id - FAILURE")
    void getBookDTOByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                sut.getBookDTOById(1), ErrorMessages.BOOK_NOT_FOUND);
    }

    @Test
    @DisplayName("Create Book - SUCCESS")
    void createBookSuccess() throws DuplicateEntityException {

        Book bookToBeSaved = Book
                .builder()
                .title(postBook.getTitle())
                .author(postBook.getAuthor())
                .description(postBook.getDescription())
                .price(postBook.getPrice())
                .availability(postBook.isAvailability())
                .genre(genre)
                .isbn(postBook.getIsbn())
                .publicationYear(postBook.getPublicationYear())
                .build();

        doReturn(false).when(repository).existsByIsbn(any());
        doReturn(book).when(repository).save(any());
        doReturn(genre).when(genreService).getGenreById(anyInt());

        BookRequestDTO returnedBook = sut.createBook(postBook);

        assertNotNull(returnedBook);
        verify(repository).existsByIsbn(postBook.getIsbn());
        verify(genreService).getGenreById(postBook.getGenreId());
        verify(repository).save(bookToBeSaved);
    }

    @Test
    @DisplayName("Create Book - DUPLICATE ERROR")
    void createBookThrowsDuplicateEntityException() {

        doReturn(true).when(repository).existsByIsbn("9780452278905");

        assertThrows(DuplicateEntityException.class, () ->
                sut.createBook(postBook), ErrorMessages.BOOK_ISBN_REGISTERED);
    }

    @Test
    @DisplayName("Create Book - GENRE NOT FOUND")
    void createBookThrowsNoSuchElementException() {

        doThrow(NoSuchElementException.class).when(genreService).getGenreById(postBook.getGenreId());

        assertThrows(NoSuchElementException.class, () ->
                sut.createBook(postBook), ErrorMessages.GENRE_NOT_FOUND);
    }

    @Test
    @DisplayName("Update Book - SUCCESS")
    void updateBookSuccess() {

        doReturn(Optional.of(book)).when(repository).findById(anyInt());
        doReturn(genre).when(genreService).getGenreById(anyInt());

        BookRequestDTO returnedBook = sut.updateBook(bookDTO);

        assertEquals(bookDTO, returnedBook);
        verify(repository).findById(bookDTO.getBookId());
        verify(genreService).getGenreById(bookDTO.getGenreId());
    }

    @Test
    @DisplayName("Update Book - NOT FOUND")
    void updateBookThrowsNotSuchElementException() {

        doReturn(Optional.empty()).when(repository).findById(bookDTO.getBookId());

        assertThrows(NoSuchElementException.class, () ->
                sut.updateBook(bookDTO), ErrorMessages.BOOK_NOT_FOUND);
    }

    @Test
    @DisplayName("Delete Book")
    void deleteBook() {

        doReturn(true).when(repository).existsById(1);

        sut.deleteBook(1);

        verify(repository).deleteById(1);
    }

    @Test
    @DisplayName("Delete Book - NOT FOUND")
    void deleteBookThrowsNotSuchElementException() {
        doReturn(false).when(repository).existsById(1);
        assertThrows(NoSuchElementException.class, () ->
                sut.deleteBook(1), ErrorMessages.BOOK_NOT_FOUND);
    }
}
