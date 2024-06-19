package com.bookstore.servicetests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.CartMapper;
import com.bookstore.repositories.CartRepository;
import com.bookstore.services.implementations.CartService;
import com.bookstore.services.interfaces.ICartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class CartServiceTests {

    private ICartService sut;

    @MockBean
    private CartRepository repository;

    @Autowired
    private CartMapper cartMapper;

    private Cart cart;
    private User user;
    private CartResponseDTO cartResponseDTO;

    @BeforeEach
    void setUp() {

        sut = new CartService(cartMapper, repository);

        user = User.builder().userId(1).build();

        cart = Cart
                .builder()
                .cartId(1)
                .user(user)
                .createdAt(LocalDate.now())
                .build();

        cartResponseDTO = cartMapper.cartToCartResponseDTO(cart);
    }

    @Test
    @DisplayName("Get All Carts")
    void getAllCarts() {

        List<Cart> carts = List.of(cart);
        List<CartResponseDTO> expectedList = List.of(cartResponseDTO);

        doReturn(carts).when(repository).findAll();

        List<CartResponseDTO> fetchedList = sut.getAllCarts();

        assertFalse(fetchedList.isEmpty());
        assertEquals(expectedList, fetchedList);
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Get Cart By Id - FOUND")
    void getCartByIdFound() {

        doReturn(Optional.of(cart)).when(repository).findById(cart.getCartId());

        Cart returnedCart = sut.getCartById(cart.getCartId());

        assertEquals(cart, returnedCart);
    }

    @Test
    @DisplayName("Get Cart By Id - NOT FOUND")
    void getCartByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                sut.getCartById(1), ErrorMessages.CART_NOT_FOUND);
    }

    @Test
    @DisplayName("Get Cart DTO By Id - FOUND")
    void getCartDTOByIdFound() {

        doReturn(Optional.of(cart)).when(repository).findById(cart.getCartId());

        CartResponseDTO returnedCart = sut.getCartDTOById(1);

        assertEquals(cartResponseDTO, returnedCart);
    }

    @Test
    @DisplayName("Get CartDTO By Id - NOT FOUND")
    void getCartDTOByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                sut.getCartDTOById(1), ErrorMessages.CART_NOT_FOUND);
    }

    @Test
    @DisplayName("Get CartDTO By User Id - FOUND")
    void getCartDTOByUserId() {

        doReturn(Optional.of(cart)).when(repository).findByUserUserId(cart.getUser().getUserId());

        CartResponseDTO returnedCart = sut.getCartByUserId(cart.getUser().getUserId());

        assertEquals(cartResponseDTO, returnedCart);
    }

    @Test
    @DisplayName("Get CartDTO By User Id - NOT FOUND")
    void getCartDTOByUserIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(repository).findByUserUserId(1);

        assertThrows(NoSuchElementException.class, () ->
                sut.getCartByUserId(1), ErrorMessages.CART_NOT_FOUND);
    }

    @Test
    @DisplayName("Create Cart - SUCCESS")
    void createCartSuccess() throws DuplicateEntityException {

        doReturn(false).when(repository).existsByUserUserId(any());
        doReturn(cart).when(repository).save(any());

        sut.createCart(user);

        Cart cartToBeSaved = Cart
                .builder()
                .user(user)
                .createdAt(LocalDate.now())
                .build();

        verify(repository).existsByUserUserId(user.getUserId());
        verify(repository).save(cartToBeSaved);
    }

    @Test
    @DisplayName("Create Cart - DUPLICATE")
    void createCartThrowsDuplicateEntityException() {

        doReturn(true).when(repository).existsByUserUserId(user.getUserId());

        assertThrows(DuplicateEntityException.class, () ->
                sut.createCart(user), ErrorMessages.CART_USER_ASSIGNMENT);
    }
}
