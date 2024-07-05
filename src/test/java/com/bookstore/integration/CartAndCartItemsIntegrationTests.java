package com.bookstore.integration;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;


import static com.bookstore.util.JSONHelperClass.toJson;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CartAndCartItemsIntegrationTests extends BaseIntegrationTest {

    private MockMvc mockMvc;
    private final CustomFaker faker = new CustomFaker();

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private CartItemRepository cartItemRepository;

    private Book book;
    private Cart cart;

    @BeforeEach
    void setUp(WebApplicationContext wac) {

        mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .build();

        Genre genre = genreRepository.save(faker.genre().generateGenre());
        book = bookRepository.save(faker.bookProvider().generateBook(genre));
        User user = userRepository.save(faker.user().generateUser());
        cart = cartRepository.save(faker.cart().generateCart(user));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void getAllCarts() throws Exception {

        mockMvc.perform(get("/carts"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(authorities = {"USER"})
    void createCartItemTest() throws Exception {

        CartItemRequestDTO postRequest = faker.cartItem().generatePostRequestDTO(cart.getCartId(), book.getBookId());

        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isCreated());

        assertTrue(cartItemRepository.existsByCartCartIdAndBookBookId(postRequest.getBookId(), postRequest.getCartId()));

        //Attempt to add the same book to the cart again
        mockMvc.perform(post("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"USER"})
    void updateCartItemTest() throws Exception {

        CartItem cartItem = cartItemRepository.save(faker.cartItem().generateCartItem(cart, book));

        CartItemRequestDTO putRequest = faker.cartItem().generatePutRequest(cartItem.getCartItemId());

        mockMvc.perform(put("/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(putRequest.getQuantity()));

    }

    @Test
    @WithMockUser(authorities = {"USER"})
    void deleteCartItemTest() throws Exception {

        CartItem cartItem = cartItemRepository.save(faker.cartItem().generateCartItem(cart, book));

        mockMvc.perform(delete("/cart-items/{cartItemId}", cartItem.getCartItemId()))
                .andExpect(status().isNoContent());

        assertFalse(cartItemRepository.existsById(cartItem.getCartItemId()));
    }
}
