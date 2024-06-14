package com.bookstore.servicetests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.User;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.services.implementations.BookService;
import com.bookstore.services.implementations.CartItemService;
import com.bookstore.services.implementations.CartService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class CartItemServiceTest {

    @Autowired
    CartItemService cartItemService;

    @MockBean
    CartItemRepository cartItemRepository;
    @MockBean
    CartService cartService;
    @MockBean
    BookService bookService;

    CartItemRequestDTO createCartItemRequestDTO = CartItemRequestDTO
            .builder()
            .cartId(1)
            .bookId(1)
            .quantity(3)
            .build();

    CartItemRequestDTO updateCartItemRequestDTO = CartItemRequestDTO
            .builder()
            .cartItemId(1)
            .quantity(2)
            .build();

    //Set up entities for the creation of cart item
    Book book = Book
            .builder()
            .bookId(1)
            .price(10)
            .build();

    User user = User
            .builder()
            .userId(1)
            .build();

    Cart cart = Cart
            .builder()
            .cartId(1)
            .user(user)
            .build();

    @Test
    @DisplayName("Create Cart Item - SUCCESS")
    void createCartItemSuccess() throws DuplicateEntityException {

        doReturn(false).when(cartItemRepository).existsByCartCartIdAndBookBookId(1, 1);

        doReturn(book).when(bookService).getBookById(1);

        doReturn(cart).when(cartService).getCartById(1);

        //The cart item is expected to be saved in this state
        CartItem cartItemToSave = CartItem.builder().cart(cart).book(book).quantity(3).totalPrice(30).build();

        //The object returned after the entity is saved
        CartItem savedCartItem = CartItem.builder().cartItemId(1).cart(cart).quantity(3).totalPrice(30).build();
        doReturn(savedCartItem).when(cartItemRepository).save(cartItemToSave);

        CartItemRequestDTO returned = cartItemService.createCartItem(createCartItemRequestDTO);

        assertNotNull(returned);
    }

    @Test
    @DisplayName("Create Cart Item - DUPLICATE")
    void createCartItemDuplicate() {

        doReturn(true).when(cartItemRepository).existsByCartCartIdAndBookBookId(1, 1);

        assertThrows(DuplicateEntityException.class, () ->
                cartItemService.createCartItem(createCartItemRequestDTO));
    }

    @Test
    @DisplayName("Create Cart Item - NOT FOUND")
    void createCartItemNotFound() {

        doThrow(NoSuchElementException.class).when(cartService).getCartById(1);

        assertThrows(NoSuchElementException.class, () ->
                cartItemService.createCartItem(createCartItemRequestDTO));
    }

    @Test
    @DisplayName("Update Cart Item - SUCCESS")
    void updateCartItemSuccess() {

        Optional<CartItem> cartItem = Optional.ofNullable(CartItem
                .builder()
                .cartItemId(1)
                .book(book)
                .cart(cart)
                .quantity(3)
                .totalPrice(30)
                .build());

        doReturn(cartItem).when(cartItemRepository).findById(1);
        assertNotNull(cartItem);

        CartItemRequestDTO expectedCartItem = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .bookId(1)
                .cartId(1)
                .quantity(2)
                .build();

        CartItemRequestDTO returnedCartItem = cartItemService.updateCartItem(updateCartItemRequestDTO);

        assertEquals(returnedCartItem, expectedCartItem);
    }

    @Test
    @DisplayName("Update Cart Item - NOT FOUND")
    void updateCartItemNotFound() {

        doReturn(Optional.empty()).when(cartItemRepository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                cartItemService.updateCartItem(updateCartItemRequestDTO));
    }

    @Test
    @DisplayName("Delete Cart Item - SUCCESS")
    void deleteCartItemSuccess() {

        doReturn(true).when(cartItemRepository).existsById(1);

        cartItemService.deleteCartItem(1);
        verify(cartItemRepository).deleteById(1);
    }

    @Test
    @DisplayName("Delete Cart Item - NOT FOUND")
    void deleteCartItemNotFound() {

        doReturn(false).when(cartItemRepository).existsById(1);

        assertThrows(NoSuchElementException.class, () ->
                cartItemService.deleteCartItem(1));
    }
}
