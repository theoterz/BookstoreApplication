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
import com.bookstore.models.modelmappers.CartItemMapperImpl;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.services.implementations.CartItemService;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
class CartItemServiceTest {

    @MockBean
    private CartItemRepository cartItemRepository;
    @MockBean
    private ICartService cartService;
    @MockBean
    private IBookService bookService;

    private final CartItemMapper cartItemMapper = new CartItemMapperImpl();

    private Book book;
    private Cart cart;
    private User user;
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
                .bookId(1)
                .quantity(3)
                .build();

        updateCartItemRequestDTO = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .quantity(2)
                .build();

        book = Book.builder().bookId(1).price(10).build();

        user = User.builder().userId(1).build();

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
    }

    @Test
    @DisplayName("Get All Cart Items")
    void getCartItemsByCartId() {

        List<CartItem> cartItems = List.of(cartItem);
        doReturn(cartItems).when(cartItemRepository).findByCartCartId(cart.getCartId());

        List<CartItem> returnedList = sut.getCartItemsByCartId(cart.getCartId());

        assertFalse(returnedList.isEmpty());
    }

    @Test
    @DisplayName("Get Cart Item DTOs By Cart Id")
    void getCartItemDTOsByCartId() {

        doReturn(cartItemDTOs).when(cartItemRepository).findCartItemDTOsByCartId(cart.getCartId());

        List<CartItemResponseDTO> returnedList = sut.getCartItemDTOsByCartId(cart.getCartId());

        assertFalse(returnedList.isEmpty());
    }

    @Test
    @DisplayName("Create Cart Item - SUCCESS")
    void createCartItemSuccess() throws DuplicateEntityException {

        doReturn(false).when(cartItemRepository)
                .existsByCartCartIdAndBookBookId(
                        cart.getCartId(), createCartItemRequestDTO.getBookId());

        doReturn(book).when(bookService).getBookById(createCartItemRequestDTO.getBookId());
        doReturn(cart).when(cartService).getCartByUser(user.getUsername());

        //The cart item is expected to be saved in this state
        CartItem cartItemToSave = CartItem
                .builder()
                .cart(cart)
                .book(book)
                .quantity(3)
                .totalPrice(30)
                .build();

        doReturn(cartItem).when(cartItemRepository).save(cartItemToSave);

        CartItemRequestDTO returned = sut.createCartItem(createCartItemRequestDTO, user.getUsername());

        assertNotNull(returned);
    }

    @Test
    @DisplayName("Create Cart Item - DUPLICATE")
    void createCartItemThrowsDuplicateEntityException() {

        doReturn(cart).when(cartService).getCartByUser(user.getUsername());
        doReturn(true).when(cartItemRepository)
                .existsByCartCartIdAndBookBookId(createCartItemRequestDTO.getBookId(), cart.getCartId());

        assertThrows(DuplicateEntityException.class, () ->
                sut.createCartItem(createCartItemRequestDTO, user.getUsername()), ErrorMessages.BOOK_ALREADY_IN_CART);
    }

    @Test
    @DisplayName("Create Cart Item - NOT FOUND")
    void createCartItemThrowsNoSuchElementException() {

        String username = user.getUsername();

        doThrow(NoSuchElementException.class).when(cartService)
                .getCartByUser(username);

        assertThrows(NoSuchElementException.class, () ->
                sut.createCartItem(createCartItemRequestDTO, username), ErrorMessages.CART_NOT_FOUND);
    }

    @Test
    @DisplayName("Update Cart Item - SUCCESS")
    void updateCartItemSuccess() {

        doReturn(Optional.of(cartItem)).when(cartItemRepository).findById(updateCartItemRequestDTO.getCartItemId());

        CartItemRequestDTO expectedCartItem = CartItemRequestDTO
                .builder()
                .cartItemId(1)
                .bookId(1)
                .quantity(2)
                .build();

        CartItemRequestDTO returnedCartItem = sut.updateCartItem(updateCartItemRequestDTO);

        assertEquals(returnedCartItem, expectedCartItem);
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
    @DisplayName("Delete Cart Item")
    void deleteCartItem() {

        doReturn(true).when(cartItemRepository).existsById(1);

        sut.deleteCartItem(1);
        verify(cartItemRepository).deleteById(1);
    }
}
