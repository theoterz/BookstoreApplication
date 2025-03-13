package com.bookstore.controllertests;

import static com.bookstore.util.JSONHelperClass.toJson;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bookstore.controllers.BooksController;
import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.services.interfaces.IBookService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
class BooksControllerTests {

  @Mock private IBookService bookService;

  private MockMvc mockMvc;

  private BookRequestDTO putBookRequest;
  private BookRequestDTO postBookRequest;
  private final List<BookResponseDTO> books = new ArrayList<>();

  private final CustomFaker faker = new CustomFaker();

  @BeforeEach
  void setUp() {

    this.mockMvc =
        MockMvcBuilders.standaloneSetup(new BooksController(bookService))
            .setControllerAdvice(ControllerExceptionHandler.class)
            .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
            .build();

    postBookRequest = faker.bookProvider().generatePostRequestDTO(1);

    putBookRequest = faker.bookProvider().generatePutRequestDTO(1, 1);
  }

  @Test
  @DisplayName("Get All Books")
  void getAllBooks() throws Exception {

    Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Order.asc("title")));

    Page<BookResponseDTO> page = new PageImpl<>(books, pageable, books.size());

    when(bookService.getAllBooks(
            anyString(), anyString(), anyString(), anyDouble(), anyDouble(), any(Pageable.class)))
        .thenReturn(page);

    mockMvc
        .perform(
            get("/books")
                .param("bookTitle", "Book")
                .param("authorName", "Author")
                .param("genreName", "Fantasy")
                .param("minPrice", "9.99")
                .param("maxPrice", "20.00")
                .param("page", "0")
                .param("size", "2")
                .param("sort", "title,asc"))
        .andExpect(status().isOk())
        .andExpect(content().json(toJson(page)));
  }

  @Test
  @DisplayName("Get Book by Id - FOUND")
  void getBookByIdFound() throws Exception {

    BookResponseDTO book =
        new BookResponseDTO(1, "Book Title", "Book Author", "Description", 9.99, true, "Fantasy");

    when(bookService.getBookDTOById(anyInt())).thenReturn(book);

    mockMvc
        .perform(get("/books/{id}", 1))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(book)));
  }

  @Test
  @DisplayName("Get book by Id - NOT FOUND")
  void getBookByIdThrowsNoSuchElementException() throws Exception {

    when(bookService.getBookDTOById(anyInt())).thenThrow(NoSuchElementException.class);

    mockMvc.perform(get("/books/{id}", 1)).andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Create Book - SUCCESS")
  void createBookSuccess() throws Exception {

    BookRequestDTO createdBook = faker.bookProvider().generatePostRequestDTO(1);

    when(bookService.createBook(any())).thenReturn(createdBook);

    mockMvc
        .perform(
            post("/books").contentType(MediaType.APPLICATION_JSON).content(toJson(postBookRequest)))
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(createdBook)));
  }

  @Test
  @DisplayName("Create Book - DUPLICATE BOOK")
  void createBookThrowsDuplicateEntityException() throws Exception {

    when(bookService.createBook(any())).thenThrow(DuplicateEntityException.class);

    mockMvc
        .perform(
            post("/books").contentType(MediaType.APPLICATION_JSON).content(toJson(postBookRequest)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("Create Book - GENRE NOT FOUND")
  void createBookThrowsNoSuchElementException() throws Exception {

    when(bookService.createBook(any())).thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(
            post("/books").contentType(MediaType.APPLICATION_JSON).content(toJson(postBookRequest)))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Create Book - VALIDATION ERROR")
  void createBookThrowsMethodArgumentNotValidException() throws Exception {

    BookRequestDTO notValidPostBook =
        BookRequestDTO.builder()
            .bookId(1)
            .description("Description")
            .price(-1)
            .available(true)
            .genreId(-1)
            .isbn("9780452-278905")
            .publicationYear(LocalDate.of(1996, 1, 1))
            .build();

    mockMvc
        .perform(
            post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(notValidPostBook)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(6));
  }

  @Test
  @DisplayName("Update Book - SUCCESS")
  void updateBookSuccess() throws Exception {

    BookRequestDTO updatedBook = faker.bookProvider().generatePutRequestDTO(1, 1);

    when(bookService.updateBook(any(BookRequestDTO.class))).thenReturn(updatedBook);

    mockMvc
        .perform(
            put("/books").contentType(MediaType.APPLICATION_JSON).content(toJson(putBookRequest)))
        .andExpect(status().isOk())
        .andExpect(content().json(toJson(updatedBook)));
  }

  // A NoSuchElementException is thrown when a book or genre doesn't exist, so the test covers both
  // cases.
  @Test
  @DisplayName("Update Book - NOT FOUND")
  void updateBookThrowsNoSuchElementException() throws Exception {

    when(bookService.updateBook(any(BookRequestDTO.class))).thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(
            put("/books").contentType(MediaType.APPLICATION_JSON).content(toJson(putBookRequest)))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Update Book - VALIDATION ERROR")
  void updateBookThrowsMethodArgumentNotValidException() throws Exception {

    BookRequestDTO notValidPutBook =
        BookRequestDTO.builder()
            .description("Description")
            .price(-1)
            .available(true)
            .genreId(-1)
            .isbn("9780452-278905")
            .publicationYear(LocalDate.of(1996, 1, 1))
            .build();

    mockMvc
        .perform(
            put("/books").contentType(MediaType.APPLICATION_JSON).content(toJson(notValidPutBook)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(6));
  }

  @Test
  @DisplayName("Delete Book")
  void deleteBook() throws Exception {

    mockMvc.perform(delete("/books/{id}", 1)).andExpect(status().isNoContent());

    verify(bookService).deleteBook(anyInt());
  }
}
