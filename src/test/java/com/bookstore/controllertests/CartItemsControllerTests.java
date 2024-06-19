package com.bookstore.controllertests;

import com.bookstore.controllers.CartItemsController;
import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.services.interfaces.ICartItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.NoSuchElementException;

import static com.bookstore.util.JSONHelperClass.toJson;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class CartItemsControllerTests {

    @MockBean
    private ICartItemService cartItemService;

    private MockMvc mockMvc;
    private CartItemRequestDTO postCartItem;
    private CartItemRequestDTO putCartItem;
    private CartItemRequestDTO cartItemDTO;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new CartItemsController(cartItemService))
                .setControllerAdvice(ControllerExceptionHandler.class)
                .build();

        postCartItem = CartItemRequestDTO
                .builder()
                .cartId(1)
                .bookId(1)
                .quantity(3)
                .build();

        putCartItem  = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .quantity(3)
                .build();

        cartItemDTO = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .cartId(1)
                .bookId(1)
                .quantity(3)
                .build();
    }

    @Test
    @DisplayName("Create Cart Item - SUCCESS")
    void createCartItemSuccess() throws Exception {

        doReturn(cartItemDTO).when(cartItemService).createCartItem(postCartItem);

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postCartItem)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(cartItemDTO)));
    }

    //This test covers the case where a cart or a book doesn't exist
    @Test
    @DisplayName("Create Cart Item - NOT FOUND")
    void createCartItemThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(cartItemService).createCartItem(postCartItem);

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postCartItem)))
                .andExpect(status().isNotFound());
    }

    //The test succeeds when a book is already in a cart
    @Test
    @DisplayName("Create Cart Item - DUPLICATE")
    void createCartItemThrowsDuplicateEntityException() throws Exception {

        doThrow(DuplicateEntityException.class).when(cartItemService).createCartItem(postCartItem);

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postCartItem)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Create Cart Item - VALIDATION ERROR")
    void createCartItemThrowsMethodArgumentNotValidException() throws Exception {

        CartItemRequestDTO notValidPostCartItem = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .build();

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidPostCartItem)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(4));
    }

    @Test
    @DisplayName("Update Cart Item - SUCCESS")
    void updateCartItemSuccess() throws Exception {

        doReturn(cartItemDTO).when(cartItemService).updateCartItem(putCartItem);

        mockMvc.perform(put("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putCartItem)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(cartItemDTO)));
    }

    @Test
    @DisplayName("Update Cart Item - NOT FOUND")
    void updateCartItemThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(cartItemService).updateCartItem(putCartItem);

        mockMvc.perform(put("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putCartItem)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Update Cart Item - VALIDATION ERROR")
    void updateCartItemThrowsMethodArgumentNotValidException() throws Exception {

        CartItemRequestDTO notValidPutCartItem = CartItemRequestDTO
                .builder()
                .cartId(1)
                .bookId(1)
                .quantity(-1)
                .build();

       mockMvc.perform(put("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidPutCartItem)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(4));
    }

    @Test
    @DisplayName("Delete Cart Item - SUCCESS")
    void deleteCartItemSuccess() throws Exception {

        mockMvc.perform(delete("/cart-items/{id}",1))
                .andExpect(status().isNoContent());

        verify(cartItemService, times(1)).deleteCartItem(1);
    }

    @Test
    @DisplayName("Delete Cart Item - NOT FOUND")
    void deleteCartItemThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(cartItemService).deleteCartItem(1);

        mockMvc.perform(delete("/cart-items/{id}",1))
                .andExpect(status().isNotFound());
    }
}
