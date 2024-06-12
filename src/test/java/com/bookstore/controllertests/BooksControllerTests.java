package com.bookstore.controllertests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.services.implementations.BookService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class BooksControllerTests {

    @MockBean
    BookService bookService;

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("Get Book by Id - FOUND")
    void getBookByIdFound() throws Exception {

        BookResponseDTO book = new BookResponseDTO(1, "Book Title", "Book Author",
                "Description", 9.99, true, "Fantasy");

        doReturn(book).when(bookService).getBookDTOById(1);

        mockMvc.perform(get("/books/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.title").value("Book Title"))
                .andExpect(jsonPath("$.author").value("Book Author"))
                .andExpect(jsonPath("$.description").value("Description"))
                .andExpect(jsonPath("$.price").value(9.99))
                .andExpect(jsonPath("$.availability").value(true))
                .andExpect(jsonPath("$.genreName").value("Fantasy"));
    }

    @Test
    @DisplayName("Get book by Id - NOT FOUND")
    void getBookByIdNotFound() throws Exception {

        doThrow(NoSuchElementException.class).when(bookService).getBookDTOById(1);

        mockMvc.perform(get("/books/{id}", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Create Book - SUCCESS")
    void createBookSuccess() throws Exception {

        BookRequestDTO postBook = new BookRequestDTO(null, "Book Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        BookRequestDTO createdBook = new BookRequestDTO(1, "Book Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        doReturn(createdBook).when(bookService).createBook(postBook);

        mockMvc.perform(post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(postBook)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.title").value("Book Title"))
                .andExpect(jsonPath("$.author").value("Book Author"))
                .andExpect(jsonPath("$.description").value("Description"))
                .andExpect(jsonPath("$.price").value(12.99))
                .andExpect(jsonPath("$.availability").value(true))
                .andExpect(jsonPath("$.genreId").value(1))
                .andExpect(jsonPath("$.isbn").value("9780452278905"))
                .andExpect(jsonPath("$.publicationYear").value("1996-01-01"))
                .andExpect(jsonPath("$.publisher").value(nullValue()));
    }

    @Test
    @DisplayName("Create Book - DUPLICATE BOOK")
    void createBookDuplicate() throws Exception {

        BookRequestDTO postBook = new BookRequestDTO(null, "Book Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        doThrow(DuplicateEntityException.class).when(bookService).createBook(postBook);

        mockMvc.perform(post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(postBook)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Create Book - GENRE NOT FOUND")
    void createBookGenreNotFound() throws Exception {

        BookRequestDTO postBook = new BookRequestDTO(null, "Book Title", "Book Author",
                "Description", 12.99, true, 100, "9780452278905",
                LocalDate.of(1996,1,1), null);

        doThrow(NoSuchElementException.class).when(bookService).createBook(postBook);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postBook)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Create Book - VALIDATION ERROR")
    void createBookValidationError() throws Exception {

        BookRequestDTO postBook = new BookRequestDTO(1, " ", " ",
                "Description", -1, true, -1, "9780452-278905",
                LocalDate.of(1996,1,1), null);


        MvcResult result = mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postBook)))
                        .andExpect(status().isBadRequest())
                .andReturn();

        JSONArray errorsArray = getErrorsArray(result);

        //Tests if all the validation errors are caught
        assertNotNull(errorsArray);
        assertEquals(6, errorsArray.length());
    }

    @Test
    @DisplayName("Update Book - SUCCESS")
    void updateBookSuccess() throws Exception {

        BookRequestDTO putBook = new BookRequestDTO(1, "Another Title", "Book Author",
                "Description", 12.99, true, 1, null,
                LocalDate.of(1996,1,1), null);

        BookRequestDTO updatedBook = new BookRequestDTO(1, "Another Title", "Book Author",
                "Description", 12.99, true, 1, "9780452278905",
                LocalDate.of(1996,1,1), null);

        doReturn(updatedBook).when(bookService).updateBook(putBook);

        mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putBook)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.title").value("Another Title"))
                .andExpect(jsonPath("$.author").value("Book Author"))
                .andExpect(jsonPath("$.description").value("Description"))
                .andExpect(jsonPath("$.price").value(12.99))
                .andExpect(jsonPath("$.availability").value(true))
                .andExpect(jsonPath("$.genreId").value(1))
                .andExpect(jsonPath("$.isbn").value("9780452278905"))
                .andExpect(jsonPath("$.publicationYear").value("1996-01-01"))
                .andExpect(jsonPath("$.publisher").value(nullValue()));
    }

    //A NoSuchElementException is thrown when a book or genre doesn't exist, so the test covers both cases.
    @Test
    @DisplayName("Update Book - NOT FOUND")
    void updateBookNotFound() throws Exception {

        BookRequestDTO putBook = new BookRequestDTO(1, "Another Title", "Book Author",
                "Description", 12.99, true, 1, null,
                LocalDate.of(1996,1,1), null);

        doThrow(NoSuchElementException.class).when(bookService).updateBook(putBook);

        mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putBook)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Update Book - VALIDATION ERROR")
    void updateBookValidationError() throws Exception {

        BookRequestDTO putBook = new BookRequestDTO(null ," ", " ",
                "Description", -1, true, -1, "9780452-278905",
                LocalDate.of(1996,1,1), null);

        MvcResult result = mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putBook)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JSONArray errorsArray = getErrorsArray(result);

        //Tests if all the validation errors are caught
        assertNotNull(errorsArray);
        assertEquals(6, errorsArray.length());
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
    void deleteBookFailure() throws Exception {

        doThrow(NoSuchElementException.class).when(bookService).deleteBook(1);

        mockMvc.perform(delete("/books/{id}", 1))
                .andExpect(status().isNotFound());
    }

    private String toJson(Object object) {

        try {
            return new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(object);
        } catch (JsonProcessingException exception) {
            throw new RuntimeException(exception);
        }
    }

    private JSONArray getErrorsArray(MvcResult result) {

        try {
            String responseContent = result.getResponse().getContentAsString();
            JSONObject jsonObject = new JSONObject(responseContent);
            return jsonObject.getJSONArray("errors");
        } catch (JSONException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }
}
