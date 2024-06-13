package com.bookstore.controllertests;

import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.services.implementations.CartItemService;
import com.bookstore.services.implementations.CartService;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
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

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class CartsControllerTests {

    @MockBean
    CartService cartService;

    @MockBean
    CartItemService cartItemService;

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("Get Cart By Id - FOUND")
    void getCartByIdFound() throws Exception {

        CartResponseDTO mockCart = new CartResponseDTO(1, 1, LocalDate.now(), null);
        List<CartItemResponseDTO> mockCartItems = List.of(
                new CartItemResponseDTO(1, 1, "Book Title", 3, 60.0),
                new CartItemResponseDTO(2, 1, "Another Title", 1, 9.99)
        );

        doReturn(mockCart).when(cartService).getCartDTOById(1);
        doReturn(mockCartItems).when(cartItemService).getCartItemDTOsByCartId(1);

        MvcResult result = mockMvc.perform(get("/carts/{id}",1))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.createdAt").value(LocalDate.now().toString()))
                .andReturn();

        JSONArray cartItemsArray = getJSONArray(result, "cartItems");

        assertNotNull(cartItemsArray);
        assertEquals(2, cartItemsArray.length());
    }

    @Test
    @DisplayName("Get Cart By Id - NOT FOUND")
    void getCartByIdNotFound() throws Exception {

        doThrow(NoSuchElementException.class).when(cartService).getCartDTOById(1);

        mockMvc.perform(get("/carts/{id}", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Get Cart By User Id - FOUND")
    void getCartByUserIdFound() throws Exception {

        CartResponseDTO mockCart = new CartResponseDTO(1, 2, LocalDate.now(), null);

        List<CartItemResponseDTO> mockCartItems = List.of(
                new CartItemResponseDTO(1, 1, "Book Title", 3, 60.0),
                new CartItemResponseDTO(2, 1, "Another Title", 1, 9.99)
        );

        doReturn(mockCart).when(cartService).getCartByUserId(2);
        doReturn(mockCartItems).when(cartItemService).getCartItemDTOsByUserId(2);

        MvcResult result = mockMvc.perform(get("/carts/user/{id}",2))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.userId").value(2))
                .andExpect(jsonPath("$.createdAt").value(LocalDate.now().toString()))
                .andReturn();

        JSONArray cartItemsArray = getJSONArray(result, "cartItems");

        assertNotNull(cartItemsArray);
        assertEquals(2, cartItemsArray.length());
    }

    @Test
    @DisplayName("Get Cart By User Id - NOT FOUND")
    void getCartByUserIdNotFound() throws Exception {

        doThrow(NoSuchElementException.class).when(cartService).getCartByUserId(2);

        mockMvc.perform(get("/carts/user/{id}", 2))
                .andExpect(status().isNotFound());
    }

    private JSONArray getJSONArray(MvcResult result, String arrayName) {

        try {
            String responseContent = result.getResponse().getContentAsString();
            JSONObject jsonObject = new JSONObject(responseContent);
            return jsonObject.getJSONArray(arrayName);
        } catch (JSONException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }
}
