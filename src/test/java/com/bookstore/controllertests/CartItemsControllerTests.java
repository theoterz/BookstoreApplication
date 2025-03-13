package com.bookstore.controllertests;

import static com.bookstore.util.JSONHelperClass.toJson;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bookstore.controllers.CartItemsController;
import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.services.interfaces.ICartItemService;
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
class CartItemsControllerTests {

  @Mock private ICartItemService cartItemService;

  private MockMvc mockMvc;
  private CartItemRequestDTO postCartItem;
  private CartItemRequestDTO cartItemDTO;

  private final CustomFaker faker = new CustomFaker();

  @BeforeEach
  void setUp() {

    mockMvc =
        MockMvcBuilders.standaloneSetup(new CartItemsController(cartItemService))
            .setControllerAdvice(ControllerExceptionHandler.class)
            .build();

    postCartItem = faker.cartItem().generatePostRequestDTO(1, 1);

    cartItemDTO = faker.cartItem().generatePutRequest(1);
  }

  @Test
  @DisplayName("Create Cart Item - SUCCESS")
  void createCartItemSuccess() throws Exception {

    when(cartItemService.createCartItem(any(CartItemRequestDTO.class))).thenReturn(cartItemDTO);

    mockMvc
        .perform(
            post("/cart-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(postCartItem)))
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(cartItemDTO)));
  }

  // This test covers the case where a cart or a book doesn't exist
  @Test
  @DisplayName("Create Cart Item - NOT FOUND")
  void createCartItemThrowsNoSuchElementException() throws Exception {

    when(cartItemService.createCartItem(any(CartItemRequestDTO.class)))
        .thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(
            post("/cart-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(postCartItem)))
        .andExpect(status().isNotFound());
  }

  // The test succeeds when a book is already in a cart
  @Test
  @DisplayName("Create Cart Item - DUPLICATE")
  void createCartItemThrowsDuplicateEntityException() throws Exception {

    when(cartItemService.createCartItem(any(CartItemRequestDTO.class)))
        .thenThrow(DuplicateEntityException.class);

    mockMvc
        .perform(
            post("/cart-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(postCartItem)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("Create Cart Item - VALIDATION ERROR")
  void createCartItemThrowsMethodArgumentNotValidException() throws Exception {

    CartItemRequestDTO notValidPostCartItem = CartItemRequestDTO.builder().cartItemId(1).build();

    mockMvc
        .perform(
            post("/cart-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(notValidPostCartItem)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(4));
  }

  @Test
  @DisplayName("Update Cart Item - SUCCESS")
  void updateCartItemSuccess() throws Exception {

    when(cartItemService.updateCartItem(any(CartItemRequestDTO.class))).thenReturn(postCartItem);

    mockMvc
        .perform(
            put("/cart-items").contentType(MediaType.APPLICATION_JSON).content(toJson(cartItemDTO)))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(postCartItem)));
  }

  @Test
  @DisplayName("Update Cart Item - NOT FOUND")
  void updateCartItemThrowsNoSuchElementException() throws Exception {

    when(cartItemService.updateCartItem(any(CartItemRequestDTO.class)))
        .thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(
            put("/cart-items").contentType(MediaType.APPLICATION_JSON).content(toJson(cartItemDTO)))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Update Cart Item - VALIDATION ERROR")
  void updateCartItemThrowsMethodArgumentNotValidException() throws Exception {

    CartItemRequestDTO notValidPutCartItem =
        CartItemRequestDTO.builder().cartId(1).bookId(1).quantity(-1).build();

    mockMvc
        .perform(
            put("/cart-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(notValidPutCartItem)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(4));
  }

  @Test
  @DisplayName("Delete Cart Item")
  void deleteCartItem() throws Exception {

    mockMvc.perform(delete("/cart-items/{id}", 1)).andExpect(status().isNoContent());

    verify(cartItemService, times(1)).deleteCartItem(1);
  }
}
