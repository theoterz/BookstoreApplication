package com.bookstore.servicetests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.bookstore.data.fakers.CustomFaker;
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
import java.util.*;
import org.assertj.core.api.Assertions;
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

  @Mock private IGenreService genreService;

  @Mock private BookRepository repository;

  @Mock private CacheService cacheService;

  @Mock private BookMapper bookMapper;

  @InjectMocks private BookService sut;

  private Book book;
  private Genre genre;
  private BookRequestDTO bookDTO;
  private BookRequestDTO postBook;
  private final List<Book> books = new ArrayList<>();

  private final CustomFaker faker = new CustomFaker();

  @BeforeEach
  void setUp() {

    genre = faker.genre().generateGenre();
    genre.setGenreId(1);

    book = faker.bookProvider().generateBook(genre);
    book.setBookId(1);

    postBook = faker.bookProvider().generatePostRequestDTO(genre.getGenreId());

    bookDTO = faker.bookProvider().generatePutRequestDTO(book.getBookId(), genre.getGenreId());

    books.add(book);

    lenient().when(bookMapper.bookRequestDTOToBook(any())).thenReturn(book);
    lenient().when(bookMapper.bookToBookRequestDTO(any())).thenReturn(postBook);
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

    Assertions.assertThat(fetchedPage.getContent()).isNotNull().isNotEmpty();
  }

  @Test
  @DisplayName("Get Book By Id - SUCCESS")
  void getBookByIdSuccess() {

    when(repository.findById(anyInt())).thenReturn(Optional.of(book));

    Book returnedBook = sut.getBookById(book.getBookId());

    Assertions.assertThat(returnedBook).isNotNull().isEqualTo(book);
  }

  @Test
  @DisplayName("Get Book By Id - FAILURE")
  void getBookByIdThrowsNotSuchElementException() {

    when(repository.findById(anyInt())).thenReturn(Optional.empty());

    Assertions.assertThatThrownBy(() -> sut.getBookById(1))
        .isInstanceOf(NoSuchElementException.class);
  }

  @Test
  @DisplayName("Get BookDTO By Id - SUCCESS")
  void getBookDTOByIdSuccess() {

    BookResponseDTO expectedBookDTO = bookMapper.bookToBookResponseDTO(book);

    when(repository.findById(anyInt())).thenReturn(Optional.of(book));

    BookResponseDTO returnedBook = sut.getBookDTOById(book.getBookId());

    Assertions.assertThat(returnedBook).isEqualTo(expectedBookDTO);
  }

  @Test
  @DisplayName("Get BookDTO By Id - FAILURE")
  void getBookDTOByIdThrowsNoSuchElementException() {

    when(repository.findById(anyInt())).thenReturn(Optional.empty());

    Assertions.assertThatThrownBy(() -> sut.getBookDTOById(1))
        .isInstanceOf(NoSuchElementException.class);
  }

  @Test
  @DisplayName("Create Book - SUCCESS")
  void createBookSuccess() throws DuplicateEntityException {

    when(repository.existsByIsbn(anyString())).thenReturn(false);
    when(repository.save(any())).thenReturn(book);
    when(genreService.getGenreById(anyInt())).thenReturn(genre);

    BookRequestDTO returnedBook = sut.createBook(postBook);

    Assertions.assertThat(returnedBook).isNotNull();
  }

  @Test
  @DisplayName("Create Book - DUPLICATE ERROR")
  void createBookThrowsDuplicateEntityException() {

    when(repository.existsByIsbn(anyString())).thenReturn(true);

    Assertions.assertThatThrownBy(() -> sut.createBook(postBook))
        .isInstanceOf(DuplicateEntityException.class);
  }

  @Test
  @DisplayName("Create Book - GENRE NOT FOUND")
  void createBookThrowsNoSuchElementException() {

    when(genreService.getGenreById(anyInt())).thenThrow(NoSuchElementException.class);

    Assertions.assertThatThrownBy(() -> sut.createBook(postBook))
        .isInstanceOf(NoSuchElementException.class);
  }

  @Test
  @DisplayName("Update Book - SUCCESS")
  void updateBookSuccess() {

    when(repository.findById(book.getBookId())).thenReturn((Optional.of(book)));
    when(genreService.getGenreById(anyInt())).thenReturn(genre);

    BookRequestDTO returnedBook = sut.updateBook(bookDTO);

    verify(cacheService).clearCache(anyString());

    Assertions.assertThat(returnedBook).isNotNull();
  }

  @Test
  @DisplayName("Update Book - NOT FOUND")
  void updateBookThrowsNotSuchElementException() {

    when(repository.findById(anyInt())).thenReturn(Optional.empty());

    Assertions.assertThatThrownBy(() -> sut.updateBook(bookDTO))
        .isInstanceOf(NoSuchElementException.class);
  }

  @Test
  @DisplayName("Delete Book")
  void deleteBook() {

    book.getFavoriteBy().add(faker.user().generateUser());
    when(repository.findById(anyInt())).thenReturn(Optional.of(book));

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
