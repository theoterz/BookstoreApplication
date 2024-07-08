package com.bookstore.controllertests;

import com.bookstore.controllers.CartsController;
import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.services.implementations.CartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.mvc.method.annotation.PrincipalMethodArgumentResolver;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static com.bookstore.util.JSONHelperClass.toJson;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
class CartsControllerTests {

    @MockBean
    private ICartService cartService;

    @MockBean
    private CartItemService cartItemService;


    private MockMvc mockMvc;
    private CartResponseDTO response;
    private CartResponseDTO cartResponseDTO;
    private final List<CartItemResponseDTO> cartItems = new ArrayList<>();

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new CartsController(cartService, cartItemService))
                .setControllerAdvice(ControllerExceptionHandler.class)
                .setCustomArgumentResolvers(new PrincipalMethodArgumentResolver())
                .build();

        cartResponseDTO = CartResponseDTO
                .builder()
                .cartId(1)
                .userId(1)
                .createdAt(LocalDate.now())
                .build();

        cartItems.add(new CartItemResponseDTO(1, 1, "Book Title", 3, 60.0));
        cartItems.add(new CartItemResponseDTO(2, 1, "Another Title", 1, 9.99));

        response = CartResponseDTO
                .builder()
                .cartId(1)
                .userId(1)
                .createdAt(LocalDate.now())
                .cartItems(cartItems)
                .build();
    }

    @Test
    @DisplayName("Get All Carts")
    void getAllCarts() throws Exception {

        doReturn(List.of(cartResponseDTO)).when(cartService).getAllCarts();
        doReturn(cartItems).when(cartItemService).getAllCartItemDTOs();

        //This is a void method mapping cartItems to a cart.
        doCallRealMethod().when(cartItemService).mapCartItemsToCarts(any(), anyList());

        mockMvc.perform(get("/carts"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(List.of(response))));

    }

    @Test
    @DisplayName("Get Cart By Id - FOUND")
    void getCartByIdFound() throws Exception {

        doReturn(cartResponseDTO).when(cartService).getCartDTOById(cartResponseDTO.getCartId());
        doReturn(cartItems).when(cartItemService).getCartItemDTOsByCartId(cartResponseDTO.getCartId());

        mockMvc.perform(get("/carts/{id}",cartResponseDTO.getCartId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(response)));
    }

    @Test
    @DisplayName("Get Cart By Id - NOT FOUND")
    void getCartByIdThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(cartService).getCartDTOById(cartResponseDTO.getCartId());

        mockMvc.perform(get("/carts/{id}", cartResponseDTO.getCartId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Get Cart By User - FOUND")
    void getCartByUserFound() throws Exception {

        Principal mockPrincipal = mock(Principal.class);

        doReturn(cartResponseDTO).when(cartService).getCartByUser(any());
        doReturn(cartItems).when(cartItemService).getCartItemDTOsByCartId(cartResponseDTO.getCartId());

        mockMvc.perform(get("/carts/user")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(response)));
    }

    @Test
    @DisplayName("Get Cart By User - NOT FOUND")
    void getCartByUserThrowsNoSuchElementException() throws Exception {

        Principal mockPrincipal = mock(Principal.class);

        doThrow(NoSuchElementException.class).when(cartService).getCartByUser(any());

        mockMvc.perform(get("/carts/user")
                        .principal(mockPrincipal))
                .andExpect(status().isNotFound());
    }

}
