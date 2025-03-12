package com.bookstore.servicetests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.models.modelmappers.BookMapper;
import com.bookstore.repositories.BookRepository;
import com.bookstore.services.implementations.BookService;
import com.bookstore.services.implementations.CacheService;
import com.bookstore.services.interfaces.IGenreService;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class BookServiceTests {

  @Mock
  private IGenreService genreService;

  @Mock
  private BookRepository repository;

  @Mock
  private CacheService cacheService;

  @Mock
  private BookMapper bookMapper;

  @InjectMocks
  private BookService sut;

  private Book book;
  private Genre genre;
  private BookRequestDTO bookDTO;
  private BookRequestDTO postBook;
  private final List<Book> books = new ArrayList<>();

  @BeforeEach
  void setUp() {

    genre = Genre.builder().genreId(1).name("Fantasy").build();

    book =
        Book.builder()
            .bookId(1)
            .title("Book Title")
            .author("Book Author")
            .description("Description")
            .price(9.99)
            .available(true)
            .genre(genre)
            .isbn("9780452278905")
            .publicationYear(LocalDate.of(1996, 1, 1))
            .favoriteBy(Set.of())
            .build();

    postBook =
        BookRequestDTO.builder()
            .title("Book Title")
            .author("Book Author")
            .description("Description")
            .price(9.99)
            .available(true)
            .genreId(genre.getGenreId())
            .isbn("9780452278905")
            .publicationYear(LocalDate.of(1996, 1, 1))
            .build();

    bookDTO =
            BookRequestDTO.builder()
                    .bookId(book.getBookId())
                    .title("Book Title")
                    .author("Book Author")
                    .description("Description")
                    .price(9.99)
                    .available(true)
                    .genreId(genre.getGenreId())
                    .isbn("9780452278905")
                    .publicationYear(LocalDate.of(1996, 1, 1))
                    .build();

    books.add(book);
  }

  @Test
  @DisplayName("Get All BookDTOs")
  void getAllBookDTOs() {

    Pageable pageable = PageRequest.of(0, 10);
    Page<Book> page = new PageImpl<>(books, pageable, pageable.getPageSize());

    when(bookMapper.bookToBookResponseDTO(any())).thenReturn(Mockito.mock(BookResponseDTO.class));
    when(repository.findAll(ArgumentMatchers.<Specification<Book>>any(), any(Pageable.class)))
        .thenReturn(page);

    var fetchedPage = sut.getAllBooks("title", "author", "fantasy", 0.00, 10.00, pageable);

    assertTrue(fetchedPage.hasContent());
  }

  @Test
  @DisplayName("Get Book By Id - SUCCESS")
  void getBookByIdSuccess() {

    when(repository.findById(anyInt())).thenReturn(Optional.of(book));

    Book returnedBook = sut.getBookById(book.getBookId());

    assertEquals(returnedBook, book);
  }

  @Test
  @DisplayName("Get Book By Id - FAILURE")
  void getBookByIdThrowsNotSuchElementException() {

    doReturn(Optional.empty()).when(repository).findById(1);

    assertThrows(
        NoSuchElementException.class, () -> sut.getBookById(1), ErrorMessages.BOOK_NOT_FOUND);
  }

  @Test
  @DisplayName("Get BookDTO By Id - SUCCESS")
  void getBookDTOByIdSuccess() {

    BookResponseDTO expectedBookDTO = bookMapper.bookToBookResponseDTO(book);

    doReturn(Optional.of(book)).when(repository).findById(book.getBookId());

    BookResponseDTO returnedBook = sut.getBookDTOById(book.getBookId());

    assertEquals(returnedBook, expectedBookDTO);
  }

  @Test
  @DisplayName("Get BookDTO By Id - FAILURE")
  void getBookDTOByIdThrowsNoSuchElementException() {

    doReturn(Optional.empty()).when(repository).findById(1);

    assertThrows(
        NoSuchElementException.class, () -> sut.getBookDTOById(1), ErrorMessages.BOOK_NOT_FOUND);
  }

  @Test
  @DisplayName("Create Book - SUCCESS")
  void createBookSuccess() throws DuplicateEntityException {

    when(repository.existsByIsbn(anyString())).thenReturn(false);
    when(bookMapper.bookRequestDTOToBook(any())).thenReturn(book);
    when(repository.save(any())).thenReturn(book);
    when(bookMapper.bookToBookRequestDTO(any())).thenReturn(postBook);
    when(genreService.getGenreById(anyInt())).thenReturn(genre);

    BookRequestDTO returnedBook = sut.createBook(postBook);

    assertNotNull(returnedBook);
  }

  @Test
  @DisplayName("Create Book - DUPLICATE ERROR")
  void createBookThrowsDuplicateEntityException() {

    doReturn(true).when(repository).existsByIsbn(postBook.getIsbn());

    assertThrows(
        DuplicateEntityException.class,
        () -> sut.createBook(postBook),
        ErrorMessages.BOOK_ISBN_REGISTERED);
  }

  @Test
  @DisplayName("Create Book - GENRE NOT FOUND")
  void createBookThrowsNoSuchElementException() {

    doThrow(NoSuchElementException.class).when(genreService).getGenreById(postBook.getGenreId());

    assertThrows(
        NoSuchElementException.class,
        () -> sut.createBook(postBook),
        ErrorMessages.GENRE_NOT_FOUND);
  }

  @Test
  @DisplayName("Update Book - SUCCESS")
  void updateBookSuccess() {

    when(repository.findById(book.getBookId())).thenReturn((Optional.of(book)));
    when(genreService.getGenreById(anyInt())).thenReturn(genre);
    when(bookMapper.bookRequestDTOToBook(any())).thenReturn(book);
    when(bookMapper.bookToBookRequestDTO(any())).thenReturn(bookDTO);

    BookRequestDTO returnedBook = sut.updateBook(bookDTO);

    verify(cacheService).clearCache(anyString());

    assertEquals(bookDTO, returnedBook);
  }

  @Test
  @DisplayName("Update Book - NOT FOUND")
  void updateBookThrowsNotSuchElementException() {

    doReturn(Optional.empty()).when(repository).findById(bookDTO.getBookId());

    assertThrows(
        NoSuchElementException.class, () -> sut.updateBook(bookDTO), ErrorMessages.BOOK_NOT_FOUND);
  }

  @Test
  @DisplayName("Delete Book")
  void deleteBook() {

    doReturn(Optional.of(book)).when(repository).findById(1);

    sut.deleteBook(1);

    verify(cacheService).clearCache(anyString());
    verify(repository).deleteById(1);
  }

  @Test
  @DisplayName("Delete Book - NOT FOUND")
  void deleteBookThrowsNoSuchElementException() {

    doReturn(Optional.empty()).when(repository).findById(1);

    assertThrows(
        NoSuchElementException.class, () -> sut.deleteBook(1), ErrorMessages.BOOK_NOT_FOUND);
  }
}
