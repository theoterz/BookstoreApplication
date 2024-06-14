package com.bookstore.controllertests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.services.implementations.CartItemService;
import org.json.JSONArray;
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

import java.util.NoSuchElementException;

import static com.bookstore.util.JSONHelperClass.getJSONArray;
import static com.bookstore.util.JSONHelperClass.toJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class CartItemsControllerTests {

    @MockBean
    CartItemService cartItemService;

    @Autowired
    MockMvc mockMvc;

    CartItemRequestDTO postCartItem = CartItemRequestDTO
            .builder()
            .cartId(1)
            .bookId(1)
            .quantity(3)
            .build();

    CartItemRequestDTO putCartItem = CartItemRequestDTO
            .builder()
            .cartItemId(1)
            .quantity(2)
            .build();

    @Test
    @DisplayName("Create Cart Item - SUCCESS")
    void createCartItemSuccess() throws Exception {

        CartItemRequestDTO createdCartItem = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .cartId(1)
                .bookId(1)
                .quantity(3)
                .build();

        doReturn(createdCartItem).when(cartItemService).createCartItem(postCartItem);

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postCartItem)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cartItemId").value(1))
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.quantity").value(3));
    }

    //This test covers the case where a cart or a book doesn't exist
    @Test
    @DisplayName("Create Cart Item - NOT FOUND")
    void createCartItemNotFound() throws Exception {

        doThrow(NoSuchElementException.class).when(cartItemService).createCartItem(postCartItem);

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postCartItem)))
                .andExpect(status().isNotFound());
    }

    //The test succeeds when a book is already in a cart
    @Test
    @DisplayName("Create Cart Item - DUPLICATE")
    void createCartItemDuplicate() throws Exception {

        doThrow(DuplicateEntityException.class).when(cartItemService).createCartItem(postCartItem);

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postCartItem)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Create Cart Item - VALIDATION ERROR")
    void createCartItemValidationError() throws Exception {

        CartItemRequestDTO notValidPostCartItem = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .build();

        MvcResult result = mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidPostCartItem)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JSONArray errorsArray = getJSONArray(result, "errors");

        assertNotNull(errorsArray);
        assertEquals(4, errorsArray.length());
    }

    @Test
    @DisplayName("Update Cart Item - SUCCESS")
    void updateCartItemSuccess() throws Exception {

        CartItemRequestDTO updatedCart = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .cartId(1)
                .bookId(1)
                .quantity(2)
                .build();

        doReturn(updatedCart).when(cartItemService).updateCartItem(putCartItem);

        mockMvc.perform(put("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putCartItem)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cartItemId").value(1))
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    @DisplayName("Update Cart Item - NOT FOUND")
    void updateCartItemNotFound() throws Exception {

        doThrow(NoSuchElementException.class).when(cartItemService).updateCartItem(putCartItem);

        mockMvc.perform(put("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putCartItem)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Update Cart Item - VALIDATION ERROR")
    void updateCartItemValidationError() throws Exception {

        CartItemRequestDTO notValidPutCartItem = CartItemRequestDTO
                .builder()
                .cartId(1)
                .bookId(1)
                .quantity(-1)
                .build();

        MvcResult result = mockMvc.perform(put("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidPutCartItem)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JSONArray errorsArray = getJSONArray(result, "errors");

        assertNotNull(errorsArray);
        assertEquals(4, errorsArray.length());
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
    void deleteCartItemNotFound() throws Exception {

        doThrow(NoSuchElementException.class).when(cartItemService).deleteCartItem(1);

        mockMvc.perform(delete("/cart-items/{id}",1))
                .andExpect(status().isNotFound());
    }
}
