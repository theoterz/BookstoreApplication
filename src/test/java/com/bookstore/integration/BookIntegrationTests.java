package com.bookstore.integration;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.*;
import com.bookstore.services.interfaces.IUserService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

class BookIntegrationTests extends BaseIntegrationTest {

  @Autowired private GenreRepository genreRepository;
  @Autowired private BookRepository bookRepository;
  @Autowired private IUserService userService;
  @Autowired private CartRepository cartRepository;
  @Autowired private CartItemRepository cartItemRepository;
  @Autowired private UserRepository userRepository;

  @LocalServerPort private int port;

  @Autowired private TestRestTemplate restTemplate;

  private static final String BASE_URL = "/books";

  private Genre genre;

  @BeforeEach
  void setUp() {
    genre = genreRepository.save(faker.genre().generateGenre());
  }

  @Test
  void getAllBooksTest() {

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();

    var response =
        restTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<>() {});

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

    var body = response.getBody();
    Assertions.assertThat(body).isNotNull();
  }

  @Test
  void createBookTest() {

    BookRequestDTO postRequest = faker.bookProvider().generatePostRequestDTO(genre.getGenreId());

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();

    var response = restTemplate.postForEntity(url, postRequest, BookRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

    var body = response.getBody();
    Assertions.assertThat(body).isNotNull();

    // Attempt to add the same book twice
    response = restTemplate.postForEntity(url, postRequest, BookRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @Test
  void updateBookTest() {

    Book book = bookRepository.save(faker.bookProvider().generateBook(genre));

    BookRequestDTO putRequest =
        faker.bookProvider().generatePutRequestDTO(book.getBookId(), genre.getGenreId());

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();

    var response =
        restTemplate.exchange(
            url, HttpMethod.PUT, new HttpEntity<>(putRequest), BookRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

    var body = response.getBody();
    Assertions.assertThat(body).isNotNull();
  }

  @Test
  void deleteFavoriteBookTest() throws DuplicateEntityException {
    Book book = bookRepository.save(faker.bookProvider().generateBook(genre));

    User user = userRepository.save(faker.user().generateUser());
    userService.addFavouriteBook(user.getUserId(), book.getBookId());

    var url =
        UriComponentsBuilder.fromUriString(HOST + port + BASE_URL + "/" + book.getBookId())
            .build()
            .toString();

    var response =
        restTemplate.exchange(url, HttpMethod.DELETE, null, new ParameterizedTypeReference<>() {});

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
  }

  @Test
  void deleteCartItemsWhenDeletingBookTest() {

    Book book = bookRepository.save(faker.bookProvider().generateBook(genre));
    User user = userRepository.save(faker.user().generateUser());

    Cart cart = cartRepository.save(faker.cart().generateCart(user));
    CartItem cartItem = cartItemRepository.save(faker.cartItem().generateCartItem(cart, book));

    var url =
        UriComponentsBuilder.fromUriString(HOST + port + BASE_URL + "/" + book.getBookId())
            .build()
            .toString();

    var response =
        restTemplate.exchange(url, HttpMethod.DELETE, null, new ParameterizedTypeReference<>() {});

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    Assertions.assertThat(cartItemRepository.existsById(cartItem.getCartItemId())).isFalse();
    Assertions.assertThat(bookRepository.existsById(book.getBookId())).isFalse();
  }
}
