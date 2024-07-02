package com.bookstore.controllertests;

import com.bookstore.controllers.BooksController;
import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.services.interfaces.IBookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static com.bookstore.util.JSONHelperClass.toJson;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class BooksControllerTests {

    @MockBean
    private IBookService bookService;

    private MockMvc mockMvc;

    private BookRequestDTO putBookRequest;
    private BookRequestDTO postBookRequest;
    private final List<BookResponseDTO> books = new ArrayList<>();

    @BeforeEach
    void setUp() {

        this.mockMvc = MockMvcBuilders.standaloneSetup(new BooksController(bookService))
                .setControllerAdvice(ControllerExceptionHandler.class)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        postBookRequest = BookRequestDTO
                .builder()
                .title("Book Title")
                .author("Book Author")
                .description("Description")
                .price(12.99)
                .availability(true)
                .genreId(1)
                .isbn("9780452278905")
                .publicationYear(LocalDate.of(1996, 1, 1))
                .build();

        putBookRequest = BookRequestDTO
                .builder()
                .bookId(1)
                .title("Another Title")
                .author("Book Author")
                .description("Description")
                .price(12.99)
                .availability(true)
                .genreId(1)
                .publicationYear(LocalDate.of(1996,1,1))
                .build();
    }

    @Test
    @DisplayName("Get All Books")
    void getAllBooks() throws Exception {

        Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Order.asc("title")));

        Page<BookResponseDTO> page = new PageImpl<>(books, pageable, books.size());

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        ObjectWriter ow = mapper.writer().withDefaultPrettyPrinter();
        String expectedResponse = ow.writeValueAsString(page);

        doReturn(page).when(bookService).getAllBooks("Book", "Author", "Fantasy",
                9.99, 20.00, pageable);

        mockMvc.perform(get("/books")
                        .param("bookTitle", "Book")
                        .param("authorName", "Author")
                        .param("genreName", "Fantasy")
                        .param("minPrice", "9.99")
                        .param("maxPrice", "20.00")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedResponse));
    }

    @Test
    @DisplayName("Get Book by Id - FOUND")
    void getBookByIdFound() throws Exception {

        BookResponseDTO book = new BookResponseDTO(1, "Book Title", "Book Author",
                "Description", 9.99, true, "Fantasy");

        doReturn(book).when(bookService).getBookDTOById(1);

        mockMvc.perform(get("/books/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(book)));
    }

    @Test
    @DisplayName("Get book by Id - NOT FOUND")
    void getBookByIdThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(bookService).getBookDTOById(1);

        mockMvc.perform(get("/books/{id}", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Create Book - SUCCESS")
    void createBookSuccess() throws Exception {

        BookRequestDTO createdBook = BookRequestDTO
                .builder()
                .bookId(1)
                .title("Book Title")
                .author("Book Author")
                .description("Description")
                .price(12.99)
                .availability(true)
                .genreId(1)
                .isbn("9780452278905")
                .publicationYear(LocalDate.of(1996, 1, 1))
                .build();

        doReturn(createdBook).when(bookService).createBook(postBookRequest);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postBookRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(createdBook)));
    }

    @Test
    @DisplayName("Create Book - DUPLICATE BOOK")
    void createBookThrowsDuplicateEntityException() throws Exception {

        doThrow(DuplicateEntityException.class).when(bookService).createBook(postBookRequest);

        mockMvc.perform(post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(postBookRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Create Book - GENRE NOT FOUND")
    void createBookThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(bookService).createBook(postBookRequest);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postBookRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Create Book - VALIDATION ERROR")
    void createBookThrowsMethodArgumentNotValidException() throws Exception {

        BookRequestDTO notValidPostBook = BookRequestDTO
                .builder()
                .bookId(1)
                .description("Description")
                .price(-1)
                .availability(true)
                .genreId(-1)
                .isbn("9780452-278905")
                .publicationYear(LocalDate.of(1996,1,1))
                .build();

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidPostBook)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(6));
    }

    @Test
    @DisplayName("Update Book - SUCCESS")
    void updateBookSuccess() throws Exception {

        BookRequestDTO updatedBook = BookRequestDTO
                .builder()
                .bookId(1)
                .title("Another Title")
                .author("Book Author")
                .description("Description")
                .price(12.99)
                .availability(true)
                .genreId(1)
                .isbn("9780452278905")
                .publicationYear(LocalDate.of(1996,1,1))
                .build();

        doReturn(updatedBook).when(bookService).updateBook(putBookRequest);

        mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putBookRequest)))
                .andExpect(status().isOk())
                .andExpect(content().json(toJson(updatedBook)));
    }

    //A NoSuchElementException is thrown when a book or genre doesn't exist, so the test covers both cases.
    @Test
    @DisplayName("Update Book - NOT FOUND")
    void updateBookThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(bookService).updateBook(putBookRequest);

        mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putBookRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Update Book - VALIDATION ERROR")
    void updateBookThrowsMethodArgumentNotValidException() throws Exception {

        BookRequestDTO notValidPutBook = BookRequestDTO
                .builder()
                .description("Description")
                .price(-1)
                .availability(true)
                .genreId(-1)
                .isbn("9780452-278905")
                .publicationYear(LocalDate.of(1996,1,1))
                .build();

        mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidPutBook)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(6));
    }

    @Test
    @DisplayName("Delete Book - SUCCESS")
    void deleteBookSuccess() throws Exception {

        doNothing().when(bookService).deleteBook(1);

        mockMvc.perform(delete("/books/{id}", 1))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Delete Book - NOT FOUND")
    void deleteBookThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(bookService).deleteBook(1);

        mockMvc.perform(delete("/books/{id}", 1))
                .andExpect(status().isNotFound());
    }

}
