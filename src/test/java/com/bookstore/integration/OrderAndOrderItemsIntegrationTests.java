package com.bookstore.integration;

import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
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

class OrderAndOrderItemsIntegrationTests extends BaseIntegrationTest {

  @Autowired private CartRepository cartRepository;
  @Autowired private UserRepository userRepository;
  @Autowired private BookRepository bookRepository;
  @Autowired private OrderRepository orderRepository;
  @Autowired private GenreRepository genreRepository;
  @Autowired private CartItemRepository cartItemRepository;
  @Autowired private OrderItemRepository orderItemRepository;

  @LocalServerPort private int port;

  @Autowired private TestRestTemplate restTemplate;

  private User user;
  private Cart cart;

  private static final String BASE_URL = "/orders";

  @BeforeEach
  void setUp() {
    user = userRepository.save(faker.user().generateUser());
    cart = cartRepository.save(faker.cart().generateCart(user));
    Genre genre = genreRepository.save(faker.genre().generateGenre());
    cartItemRepository.saveAll(
        faker
            .collection(
                () ->
                    faker
                        .cartItem()
                        .generateCartItem(
                            cart, bookRepository.save(faker.bookProvider().generateBook(genre))))
            .len(3, 5)
            .generate());
  }

  @Test
  void createOrderTest() {
    OrderRequestDTO postRequest = faker.order().generatePostRequest(cart.getCartId());

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();
    var response =
        restTemplate.exchange(
            url, HttpMethod.POST, new HttpEntity<>(postRequest), OrderRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    Assertions.assertThat(response.getBody()).isNotNull();

    // Test if the cart items were deleted after the order placement
    Assertions.assertThat(cartItemRepository.findCartItemDTOsByCartId(postRequest.getCartId()))
        .isEmpty();

    // Attempt to place an order while the cart is empty
    response =
        restTemplate.exchange(
            url, HttpMethod.POST, new HttpEntity<>(postRequest), OrderRequestDTO.class);
    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @Test
  void updateOrderTest() {

    Order order = orderRepository.save(faker.order().generateOrder(user));

    OrderRequestDTO putRequest = faker.order().generatePutRequest(order.getOrderId());

    var url = UriComponentsBuilder.fromUriString(HOST + port + BASE_URL).build().toString();
    var response =
        restTemplate.exchange(
            url, HttpMethod.PUT, new HttpEntity<>(putRequest), OrderRequestDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    Assertions.assertThat(response.getBody()).isNotNull();
  }

  @Test
  void deleteOrderTest() {

    Genre genre = genreRepository.save(faker.genre().generateGenre());
    Order order = orderRepository.save(faker.order().generateOrder(user));
    OrderItem orderItem =
        orderItemRepository.save(
            faker
                .orderItem()
                .generateOrderItem(
                    order, bookRepository.save(faker.bookProvider().generateBook(genre))));

    var url =
        UriComponentsBuilder.fromUriString(HOST + port + BASE_URL + "/" + order.getOrderId())
            .build()
            .toString();
    var response = restTemplate.exchange(url, HttpMethod.DELETE, null, OrderResponseDTO.class);

    Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    Assertions.assertThat(orderRepository.existsById(order.getOrderId())).isFalse();
    Assertions.assertThat(orderItemRepository.existsById(orderItem.getOrderItemId())).isFalse();
  }
}
