package com.bookstore.servicetests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.CartItemMapper;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.services.implementations.CartItemService;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class CartItemServiceTest {

    @MockBean
    private CartItemRepository cartItemRepository;
    @MockBean
    private ICartService cartService;
    @MockBean
    private IBookService bookService;

    @Autowired
    private CartItemMapper cartItemMapper;

    private Book book;
    private Cart cart;
    private CartItem cartItem;
    private ICartItemService sut;
    private CartItemRequestDTO createCartItemRequestDTO;
    private CartItemRequestDTO updateCartItemRequestDTO;
    private final List<CartItemResponseDTO> cartItemDTOs = new ArrayList<>();

    @BeforeEach
    void setUp() {

        sut = new CartItemService(cartService, cartItemMapper, bookService, cartItemRepository);

        createCartItemRequestDTO = CartItemRequestDTO
                .builder()
                .cartId(1)
                .bookId(1)
                .quantity(3)
                .build();

        updateCartItemRequestDTO = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .quantity(2)
                .build();

        book = Book.builder().bookId(1).price(10).build();

        User user = User.builder().userId(1).build();

        cart = Cart.builder().cartId(1).user(user).build();

        cartItem = CartItem
                .builder()
                .cartItemId(1)
                .book(book)
                .cart(cart)
                .quantity(3)
                .totalPrice(30)
                .build();

        CartItemResponseDTO cartItemDTO = new CartItemResponseDTO(
                cartItem.getCartItemId(),
                cart.getCartId(),
                book.getTitle(),
                cartItem.getQuantity(),
                cartItem.getTotalPrice()
        );

        cartItemDTOs.add(cartItemDTO);
    }

    @Test
    @DisplayName("Get All Cart Item DTOs")
    void getAllCartItemDTOs() {

        doReturn(cartItemDTOs).when(cartItemRepository).findAllDTOs();

        List<CartItemResponseDTO> returnedList = sut.getAllCartItemDTOs();

        assertFalse(returnedList.isEmpty());
        verify(cartItemRepository).findAllDTOs();
    }

    @Test
    @DisplayName("Get All Cart Items")
    void getCartItemsByCartId() {

        List<CartItem> cartItems = List.of(cartItem);
        doReturn(cartItems).when(cartItemRepository).findByCartCartId(anyInt());

        List<CartItem> returnedList = sut.getCartItemsByCartId(cart.getCartId());

        assertFalse(returnedList.isEmpty());
        verify(cartItemRepository).findByCartCartId(cart.getCartId());
    }

    @Test
    @DisplayName("Get Cart Item DTOs By Cart Id")
    void getCartItemDTOsByCartId() {

        doReturn(cartItemDTOs).when(cartItemRepository).findCartItemDTOsByCartId(anyInt());

        List<CartItemResponseDTO> returnedList = sut.getCartItemDTOsByCartId(cart.getCartId());

        assertFalse(returnedList.isEmpty());
        verify(cartItemRepository).findCartItemDTOsByCartId(cart.getCartId());
    }

    @Test
    @DisplayName("Get Cart Item DTOs By User Id")
    void getCartItemDTOsByUserId() {

        doReturn(cartItemDTOs).when(cartItemRepository).findCartItemByUserId(anyInt());

        List<CartItemResponseDTO> returnedList = sut.getCartItemDTOsByUserId(cart.getUser().getUserId());

        assertFalse(returnedList.isEmpty());
        verify(cartItemRepository).findCartItemByUserId(cart.getUser().getUserId());
    }

    @Test
    @DisplayName("Create Cart Item - SUCCESS")
    void createCartItemSuccess() throws DuplicateEntityException {

        doReturn(false).when(cartItemRepository)
                .existsByCartCartIdAndBookBookId(anyInt(), anyInt());

        doReturn(book).when(bookService).getBookById(anyInt());
        doReturn(cart).when(cartService).getCartById(anyInt());

        //The cart item is expected to be saved in this state
        CartItem cartItemToSave = CartItem
                .builder()
                .cart(cart)
                .book(book)
                .quantity(3)
                .totalPrice(30)
                .build();

        doReturn(cartItem).when(cartItemRepository).save(any());

        CartItemRequestDTO returned = sut.createCartItem(createCartItemRequestDTO);

        assertNotNull(returned);
        verify(cartItemRepository).existsByCartCartIdAndBookBookId(
                createCartItemRequestDTO.getBookId(), createCartItemRequestDTO.getCartId());
        verify(bookService).getBookById(createCartItemRequestDTO.getBookId());
        verify(cartService).getCartById(createCartItemRequestDTO.getCartId());
        verify(cartItemRepository).save(cartItemToSave);
    }

    @Test
    @DisplayName("Create Cart Item - DUPLICATE")
    void createCartItemThrowsDuplicateEntityException() {

        doReturn(true).when(cartItemRepository)
                .existsByCartCartIdAndBookBookId(createCartItemRequestDTO.getBookId(), createCartItemRequestDTO.getCartId());

        assertThrows(DuplicateEntityException.class, () ->
                sut.createCartItem(createCartItemRequestDTO), ErrorMessages.BOOK_ALREADY_IN_CART);
    }

    @Test
    @DisplayName("Create Cart Item - NOT FOUND")
    void createCartItemThrowsNoSuchElementException() {

        doThrow(NoSuchElementException.class).when(cartService)
                .getCartById(createCartItemRequestDTO.getCartId());

        assertThrows(NoSuchElementException.class, () ->
                sut.createCartItem(createCartItemRequestDTO), ErrorMessages.CART_NOT_FOUND);
    }

    @Test
    @DisplayName("Update Cart Item - SUCCESS")
    void updateCartItemSuccess() {

        doReturn(Optional.of(cartItem)).when(cartItemRepository).findById(anyInt());

        CartItemRequestDTO expectedCartItem = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .bookId(1)
                .cartId(1)
                .quantity(2)
                .build();

        CartItemRequestDTO returnedCartItem = sut.updateCartItem(updateCartItemRequestDTO);

        assertEquals(returnedCartItem, expectedCartItem);
        verify(cartItemRepository).findById(updateCartItemRequestDTO.getCartItemId());
    }

    @Test
    @DisplayName("Update Cart Item - NOT FOUND")
    void updateCartItemThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(cartItemRepository)
                .findById(updateCartItemRequestDTO.getCartItemId());

        assertThrows(NoSuchElementException.class, () ->
                sut.updateCartItem(updateCartItemRequestDTO), ErrorMessages.CART_ITEM_NOT_FOUND);
    }

    @Test
    @DisplayName("Delete Cart Item - SUCCESS")
    void deleteCartItemSuccess() {

        doReturn(true).when(cartItemRepository).existsById(1);

        sut.deleteCartItem(1);
        verify(cartItemRepository).deleteById(1);
    }

    @Test
    @DisplayName("Delete Cart Item - NOT FOUND")
    void deleteCartItemThrowsNoSuchElementException() {

        doReturn(false).when(cartItemRepository).existsById(1);

        assertThrows(NoSuchElementException.class, () ->
                sut.deleteCartItem(1), ErrorMessages.CART_ITEM_NOT_FOUND);
    }
}
