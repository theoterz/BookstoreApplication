package com.bookstore.integration;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.repositories.BookRepository;
import com.bookstore.repositories.GenreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static com.bookstore.util.JSONHelperClass.getJSONObject;
import static com.bookstore.util.JSONHelperClass.toJson;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GenreIntegrationTests extends BaseIntegrationTest{

    private MockMvc mockMvc;
    private final CustomFaker faker = new CustomFaker();

    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private GenreRepository genreRepository;

    @BeforeEach
    void setUp(WebApplicationContext wac) {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .build();
    }

    @Test
    @WithMockUser(authorities = {"USER"})
    void getAllGenresTest() throws Exception {

        mockMvc.perform(get("/genres"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void createGenreTest() throws Exception {
        GenreRequestDTO postRequest = faker.genre().generatePostRequestDTO();

        MvcResult response = mockMvc.perform(post("/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        String location = response.getResponse().getHeader("Location");
        assertNotNull(location);

        response = mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        GenreResponseDTO genreDTO = (GenreResponseDTO) getJSONObject(
                response.getResponse().getContentAsString(), GenreResponseDTO.class);
        assertNotNull(genreDTO);

        //Attempt to add the same genre twice
        mockMvc.perform(post("/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void updateGenreTest() throws Exception {

        Genre genre = genreRepository.save(faker.genre().generateGenre());

        GenreRequestDTO putRequest = faker.genre().generatePutRequestDTO(genre.getGenreId());

        mockMvc.perform(put("/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.genreId").value(putRequest.getGenreId()))
                .andExpect(jsonPath("$.name").value(putRequest.getName()));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void deleteGenreTest() throws Exception {

        Genre genre = genreRepository.save(faker.genre().generateGenre());

        Book book = bookRepository.save(faker.bookProvider().generateBook(genre));

        //Trying deleting the genre while it is referenced by a book
        mockMvc.perform(delete("/genres/{genreId}", genre.getGenreId()))
                .andExpect(status().isBadRequest());

        bookRepository.delete(book);

        //Trying deleting the genre when it is not referenced by any book
        mockMvc.perform(delete("/genres/{genreId}", genre.getGenreId()))
                .andExpect(status().isNoContent());

        assertFalse(genreRepository.existsById(genre.getGenreId()));
    }
}
