package com.bookstore.integration;

import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.*;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

class CartAndCartItemsIntegrationTests extends BaseIntegrationTest {

  @Autowired private UserRepository userRepository;
  @Autowired private BookRepository bookRepository;
  @Autowired private CartRepository cartRepository;
  @Autowired private GenreRepository genreRepository;
  @Autowired private CartItemRepository cartItemRepository;

  @LocalServerPort private int port;

  @Autowired private TestRestTemplate restTemplate;

  private Book book;
  private Cart cart;

  private static final String CART_BASE_URL = "/carts";
  private static final String CART_ITEM_BASE_URL = "/cart-items";

  @BeforeEach
  void setUp() {
    Genre genre = genreRepository.save(faker.genre().generateGenre());
    book = bookRepository.save(faker.bookProvider().generateBook(genre));
    User user = userRepository.save(faker.user().generateUser());
    cart = cartRepository.save(faker.cart().generateCart(user));
  }

  @Test
  void getAllCartItems() {

    var url = UriComponentsBuilder.fromUriString(HOST + port + CART_BASE_URL).build().toString();

    var response = restTemplate.exchange(url, HttpMethod.GET, null, Cart[].class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    Assertions.assertThat(response.getBody()).isNotEmpty();
  }

  @Test
  void createCartItemTest() {

    CartItemRequestDTO postRequest =
        faker.cartItem().generatePostRequestDTO(cart.getCartId(), book.getBookId());

    var url =
        UriComponentsBuilder.fromUriString(HOST + port + CART_ITEM_BASE_URL).build().toString();
    var response =
        restTemplate.exchange(
            url, HttpMethod.POST, new HttpEntity<>(postRequest), CartItemRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    Assertions.assertThat(response.getBody()).isNotNull();

    // Attempt to add the same book to the cart again
    response =
        restTemplate.exchange(
            url, HttpMethod.POST, new HttpEntity<>(postRequest), CartItemRequestDTO.class);
    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @Test
  void updateCartItemTest() {

    CartItem cartItem = cartItemRepository.save(faker.cartItem().generateCartItem(cart, book));

    CartItemRequestDTO putRequest = faker.cartItem().generatePutRequest(cartItem.getCartItemId());

    var url =
        UriComponentsBuilder.fromUriString(HOST + port + CART_ITEM_BASE_URL).build().toString();
    var response =
        restTemplate.exchange(
            url, HttpMethod.PUT, new HttpEntity<>(putRequest), CartItemRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    Assertions.assertThat(response.getBody()).isNotNull();
  }

  @Test
  void deleteCartItemTest() {

    CartItem cartItem = cartItemRepository.save(faker.cartItem().generateCartItem(cart, book));

    var url =
        UriComponentsBuilder.fromUriString(
                HOST + port + CART_ITEM_BASE_URL + "/" + cartItem.getCartItemId())
            .build()
            .toString();
    var response = restTemplate.exchange(url, HttpMethod.DELETE, null, CartItemRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
  }
}
