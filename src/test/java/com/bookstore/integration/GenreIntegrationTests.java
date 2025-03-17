package com.bookstore.integration;

import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.repositories.BookRepository;
import com.bookstore.repositories.GenreRepository;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

class GenreIntegrationTests extends BaseIntegrationTest {

  @Autowired private BookRepository bookRepository;
  @Autowired private GenreRepository genreRepository;

  @LocalServerPort private int port;

  @Autowired private TestRestTemplate restTemplate;

  private static final String BASE_URL = "/genres";

  @Test
  void getAllGenresTest() {

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();
    var response =
        restTemplate.exchange(
            url, HttpMethod.GET, null, new ParameterizedTypeReference<List<GenreResponseDTO>>() {});

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    Assertions.assertThat(response.getBody()).isNotNull();
  }

  @Test
  void createGenreTest() {
    GenreRequestDTO postRequest = faker.genre().generatePostRequestDTO();

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();
    var response =
        restTemplate.exchange(
            url, HttpMethod.POST, new HttpEntity<>(postRequest), GenreRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    Assertions.assertThat(response.getBody()).isNotNull();

    // Attempt to add the same genre twice
    response =
        restTemplate.exchange(
            url, HttpMethod.POST, new HttpEntity<>(postRequest), GenreRequestDTO.class);
    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @Test
  void updateGenreTest() {

    Genre genre = genreRepository.save(faker.genre().generateGenre());

    GenreRequestDTO putRequest = faker.genre().generatePutRequestDTO(genre.getGenreId());

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();
    var response =
        restTemplate.exchange(
            url, HttpMethod.PUT, new HttpEntity<>(putRequest), GenreRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    Assertions.assertThat(response.getBody()).isNotNull();
  }

  @Test
  void deleteGenreTest() {

    Genre genre = genreRepository.save(faker.genre().generateGenre());

    Book book = bookRepository.save(faker.bookProvider().generateBook(genre));

    // Trying deleting the genre while it is referenced by a book
    var url =
        UriComponentsBuilder.fromUriString(HOST + port + BASE_URL + "/" + genre.getGenreId())
            .build()
            .toString();
    var response = restTemplate.exchange(url, HttpMethod.DELETE, null, GenreResponseDTO.class);
    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

    bookRepository.delete(book);

    // Trying deleting the genre when it is not referenced by any book
    response = restTemplate.exchange(url, HttpMethod.DELETE, null, GenreResponseDTO.class);
    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    Assertions.assertThat(genreRepository.existsById(genre.getGenreId())).isFalse();
  }
}
