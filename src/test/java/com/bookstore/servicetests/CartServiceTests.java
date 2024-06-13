package com.bookstore.servicetests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;
import com.bookstore.repositories.CartRepository;
import com.bookstore.services.implementations.CartService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class CartServiceTests {

    @Autowired
    CartService cartService;

    @MockBean
    CartRepository repository;

    @Test
    @DisplayName("Get Cart By Id - FOUND")
    void getCartByIdFound() {

        Optional<Cart> mockCart = Optional.of(new Cart(1, new User(1, null, null, null), LocalDate.now()));
        doReturn(mockCart).when(repository).findById(1);

        Cart returnedCart = cartService.getCartById(1);

        assertEquals(mockCart.get(), returnedCart);
    }

    @Test
    @DisplayName("Get Cart By Id - NOT FOUND")
    void getCartByIdNotFound() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                cartService.getCartById(1));
    }

    @Test
    @DisplayName("Get Cart DTO By Id - FOUND")
    void getCartDTOByIdFound() {

        Optional<Cart> mockCart = Optional.of(new Cart(1, new User(1, null, null, null), LocalDate.now()));
        CartResponseDTO expectedCart = new CartResponseDTO(1, 1, LocalDate.now(), null);

        doReturn(mockCart).when(repository).findById(1);

        CartResponseDTO returnedCart = cartService.getCartDTOById(1);

        assertEquals(expectedCart, returnedCart);
    }

    @Test
    @DisplayName("Get CartDTO By Id - NOT FOUND")
    void getCartDTOByIdNotFound() {

        doReturn(Optional.empty()).when(repository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                cartService.getCartDTOById(1));
    }

    @Test
    @DisplayName("Get CartDTO By User Id - FOUND")
    void getCartDTOByUserId() {

        Optional<Cart> mockCart = Optional.of(new Cart(1, new User(1, null, null, null), LocalDate.now()));
        CartResponseDTO expectedCart = new CartResponseDTO(1, 1, LocalDate.now(), null);

        doReturn(mockCart).when(repository).findByUserUserId(1);

        CartResponseDTO returnedCart = cartService.getCartByUserId(1);

        assertEquals(expectedCart, returnedCart);
    }

    @Test
    @DisplayName("Get CartDTO By User Id - NOT FOUND")
    void getCartDTOByUserIdNotFound() {

        doReturn(Optional.empty()).when(repository).findByUserUserId(1);

        assertThrows(NoSuchElementException.class, () ->
                cartService.getCartByUserId(1));
    }

    @Test
    @DisplayName("Create Cart - SUCCESS")
    void createCartSuccess() throws DuplicateEntityException {

        User mockUser = new User(1, null, null, null);
        doReturn(false).when(repository).existsByUserUserId(1);

        cartService.createCart(mockUser);

        verify(repository, times(1)).save(any());
    }

    @Test
    @DisplayName("Create Cart - DUPLICATE")
    void createCartDuplicate() {

        User mockUser = new User(1, null, null, null);
        doReturn(true).when(repository).existsByUserUserId(1);

        assertThrows(DuplicateEntityException.class, () ->
                cartService.createCart(mockUser));
    }
}
