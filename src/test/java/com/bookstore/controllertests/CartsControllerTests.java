package com.bookstore.controllertests;

import static com.bookstore.util.JSONHelperClass.toJson;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bookstore.controllers.CartsController;
import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.services.implementations.CartItemService;
import com.bookstore.services.interfaces.ICartService;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
class CartsControllerTests {

  @Mock private ICartService cartService;

  @Mock private CartItemService cartItemService;

  private MockMvc mockMvc;
  private CartResponseDTO response;
  private CartResponseDTO cartResponseDTO;
  private final List<CartItemResponseDTO> cartItems = new ArrayList<>();

  private final CustomFaker faker = new CustomFaker();

  @BeforeEach
  void setUp() {

    mockMvc =
        MockMvcBuilders.standaloneSetup(new CartsController(cartService, cartItemService))
            .setControllerAdvice(ControllerExceptionHandler.class)
            .build();

    cartResponseDTO =
        CartResponseDTO.builder().cartId(1).userId(1).createdAt(LocalDate.now()).build();

    cartItems.add(faker.cartItem().geneateCartItemResponseDTO());
    cartItems.add(faker.cartItem().geneateCartItemResponseDTO());

    response =
        CartResponseDTO.builder()
            .cartId(1)
            .userId(1)
            .createdAt(LocalDate.now())
            .cartItems(cartItems)
            .build();
  }

  @Test
  @DisplayName("Get All Carts")
  void getAllCarts() throws Exception {

    when(cartService.getAllCarts()).thenReturn(List.of(cartResponseDTO));
    when(cartItemService.getAllCartItemDTOs()).thenReturn(cartItems);

    // This is a void method mapping cartItems to a cart.
    doCallRealMethod().when(cartItemService).mapCartItemsToCarts(any(), anyList());

    mockMvc
        .perform(get("/carts"))
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(List.of(cartResponseDTO))));
  }

  @Test
  @DisplayName("Get Cart By Id - FOUND")
  void getCartByIdFound() throws Exception {

    when(cartService.getCartDTOById(anyInt())).thenReturn(cartResponseDTO);
    when(cartItemService.getCartItemDTOsByCartId(anyInt())).thenReturn(cartItems);

    mockMvc
        .perform(get("/carts/{id}", cartResponseDTO.getCartId()))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(response)));
  }

  @Test
  @DisplayName("Get Cart By Id - NOT FOUND")
  void getCartByIdThrowsNoSuchElementException() throws Exception {

    when(cartService.getCartDTOById(anyInt())).thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(get("/carts/{id}", cartResponseDTO.getCartId()))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Get Cart By User Id - FOUND")
  void getCartByUserIdFound() throws Exception {

    when(cartService.getCartByUserId(anyInt())).thenReturn(cartResponseDTO);
    when(cartItemService.getCartItemDTOsByUserId(anyInt())).thenReturn(cartItems);

    mockMvc
        .perform(get("/carts/user/{id}", cartResponseDTO.getUserId()))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(toJson(response)));
  }

  @Test
  @DisplayName("Get Cart By User Id - NOT FOUND")
  void getCartByUserIdThrowsNoSuchElementException() throws Exception {

    when(cartService.getCartByUserId(anyInt())).thenThrow(NoSuchElementException.class);

    mockMvc
        .perform(get("/carts/user/{id}", cartResponseDTO.getUserId()))
        .andExpect(status().isNotFound());
  }
}
