package com.bookstore.controllertests;

import static com.bookstore.util.JSONHelperClass.toJson;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.controllers.GenresController;
import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ForeignKeyReferenceException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.services.interfaces.IGenreService;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
class GenresControllerTests {

  @Mock private IGenreService genreService;

  private MockMvc mockMvc;
  private GenreResponseDTO genreResponseDTO;
  private GenreRequestDTO postGenre;
  private GenreRequestDTO genreDTO;

  private final CustomFaker faker = new CustomFaker();

  @BeforeEach
  void setUp() {

    mockMvc =
        MockMvcBuilders.standaloneSetup(new GenresController(genreService))
            .setControllerAdvice(ControllerExceptionHandler.class)
            .build();

    genreResponseDTO = new GenreResponseDTO(1, "Fantasy");
    postGenre = faker.genre().generatePostRequestDTO();
    genreDTO = faker.genre().generatePutRequestDTO(1);
  }

  @Test
  @DisplayName("Get All Genres")
  void getAllGenres() throws Exception {

    List<GenreResponseDTO> list = List.of(genreResponseDTO);
    when(genreService.getGenres()).thenReturn(list);

    mockMvc
        .perform(get("/genres"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(list)));
  }

  @Test
  @DisplayName("Get Genre By Id - FOUND")
  void getGenreById() throws Exception {

    when(genreService.getGenreDTOById(anyInt())).thenReturn(genreResponseDTO);

    mockMvc
        .perform(get("/genres/{id}", genreResponseDTO.genreId()))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(genreResponseDTO)));
  }

  @Test
  @DisplayName("Get Genre By Id - NOT FOUND")
  void getGenreByIdThrowsNoSuchElementException() throws Exception {

    when(genreService.getGenreDTOById(anyInt())).thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(get("/genres/{id}", genreResponseDTO.genreId()))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Create Genre")
  void createGenre() throws Exception {

    when(genreService.createGenre(any())).thenReturn(genreDTO);

    mockMvc
        .perform(post("/genres").contentType(MediaType.APPLICATION_JSON).content(toJson(postGenre)))
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(genreDTO)));
  }

  @Test
  @DisplayName("Create Genre - DUPLICATE")
  void createGenreThrowsDuplicateEntityException() throws Exception {

    when(genreService.createGenre(any())).thenThrow(DuplicateEntityException.class);

    mockMvc
        .perform(post("/genres").contentType(MediaType.APPLICATION_JSON).content(toJson(postGenre)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("Create Genre - VALIDATION ERROR")
  void createGenreThrowsMethodArgumentNotValidException() throws Exception {

    GenreRequestDTO notValidPostDto = GenreRequestDTO.builder().genreId(1).build();

    mockMvc
        .perform(
            post("/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(notValidPostDto)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(2));
  }

  @Test
  @DisplayName("Update Genre")
  void updateGenre() throws Exception {

    when(genreService.updateGenre(any())).thenReturn(genreDTO);

    mockMvc
        .perform(put("/genres").contentType(MediaType.APPLICATION_JSON).content(toJson(genreDTO)))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(genreDTO)));
  }

  @Test
  @DisplayName("Update Genre - NOT FOUND")
  void updateGenreThrowsNoSuchElementException() throws Exception {

    when(genreService.updateGenre(any())).thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(put("/genres").contentType(MediaType.APPLICATION_JSON).content(toJson(genreDTO)))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Delete Genre")
  void deleteGenre() throws Exception {

    mockMvc.perform(delete("/genres/{id}", 1)).andExpect(status().isNoContent());

    verify(genreService).deleteGenre(1);
  }

  @Test
  @DisplayName("Delete Genre - Foreign Key Exception")
  void deleteGenreThrowsForeignKeyReferenceException() throws Exception {

    doThrow(ForeignKeyReferenceException.class).when(genreService).deleteGenre(1);

    mockMvc.perform(delete("/genres/{id}", 1)).andExpect(status().isBadRequest());
  }
}
