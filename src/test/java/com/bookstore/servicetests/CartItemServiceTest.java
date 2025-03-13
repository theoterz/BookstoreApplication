package com.bookstore.servicetests;

import static org.mockito.Mockito.*;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.exceptions.DuplicateEntityException;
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
import com.bookstore.services.interfaces.ICartService;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CartItemServiceTest {

  @Mock private CartItemRepository cartItemRepository;
  @Mock private ICartService cartService;
  @Mock private IBookService bookService;

  @Mock private CartItemMapper cartItemMapper = new CartItemMapperImpl();

  @InjectMocks private CartItemService sut;

  private Book book;
  private Cart cart;
  private CartItem cartItem;
  private CartItemRequestDTO createCartItemRequestDTO;
  private CartItemRequestDTO updateCartItemRequestDTO;
  private final List<CartItemResponseDTO> cartItemDTOs = new ArrayList<>();

  private final CustomFaker faker = new CustomFaker();

  @BeforeEach
  void setUp() {

    createCartItemRequestDTO = faker.cartItem().generatePostRequestDTO(1, 1);

    updateCartItemRequestDTO = faker.cartItem().generatePutRequest(1);

    book = faker.bookProvider().generateBook(null);
    book.setBookId(1);

    User user = faker.user().generateUser();
    user.setUserId(1);

    cart = faker.cart().generateCart(user);
    cart.setCartId(1);

    cartItem = faker.cartItem().generateCartItem(cart, book);
    cartItem.setCartItemId(1);

    CartItemResponseDTO cartItemDTO =
        new CartItemResponseDTO(
            cartItem.getCartItemId(),
            cart.getCartId(),
            book.getTitle(),
            cartItem.getQuantity(),
            cartItem.getTotalPrice());

    cartItemDTOs.add(cartItemDTO);

    lenient()
        .when(cartItemMapper.cartItemToCartItemRequestDTO(any()))
        .thenReturn(updateCartItemRequestDTO);
    lenient().when(cartItemMapper.cartItemRequestDTOToCartItem(any())).thenReturn(cartItem);
  }

  @Test
  @DisplayName("Get All Cart Item DTOs")
  void getAllCartItemDTOs() {

    when(cartItemRepository.findAllDTOs()).thenReturn(cartItemDTOs);

    List<CartItemResponseDTO> returnedList = sut.getAllCartItemDTOs();

    Assertions.assertThat(returnedList).isNotEmpty();
  }

  @Test
  @DisplayName("Get All Cart Items")
  void getCartItemsByCartId() {

    List<CartItem> cartItems = List.of(cartItem);
    when(cartItemRepository.findByCartCartId(anyInt())).thenReturn(cartItems);

    List<CartItem> returnedList = sut.getCartItemsByCartId(cart.getCartId());

    Assertions.assertThat(returnedList).isNotEmpty();
  }

  @Test
  @DisplayName("Get Cart Item DTOs By Cart Id")
  void getCartItemDTOsByCartId() {

    when(cartItemRepository.findCartItemDTOsByCartId(anyInt())).thenReturn(cartItemDTOs);

    List<CartItemResponseDTO> returnedList = sut.getCartItemDTOsByCartId(cart.getCartId());

    Assertions.assertThat(returnedList).isNotEmpty();
  }

  @Test
  @DisplayName("Get Cart Item DTOs By User Id")
  void getCartItemDTOsByUserId() {

    when(cartItemRepository.findCartItemByUserId(anyInt())).thenReturn(cartItemDTOs);

    List<CartItemResponseDTO> returnedList =
        sut.getCartItemDTOsByUserId(cart.getUser().getUserId());

    Assertions.assertThat(returnedList).isNotEmpty();
  }

  @Test
  @DisplayName("Create Cart Item - SUCCESS")
  void createCartItemSuccess() throws DuplicateEntityException {

    when(cartItemRepository.existsByCartCartIdAndBookBookId(anyInt(), anyInt())).thenReturn(false);
    when(bookService.getBookById(anyInt())).thenReturn(book);
    when(cartService.getCartById(anyInt())).thenReturn(cart);
    when(cartItemRepository.save(any())).thenReturn(cartItem);

    CartItemRequestDTO returned = sut.createCartItem(createCartItemRequestDTO);

    Assertions.assertThat(returned).isNotNull();
  }

  @Test
  @DisplayName("Create Cart Item - DUPLICATE")
  void createCartItemThrowsDuplicateEntityException() {

    when(cartItemRepository.existsByCartCartIdAndBookBookId(anyInt(), anyInt())).thenReturn(true);

    Assertions.assertThatThrownBy(() -> sut.createCartItem(createCartItemRequestDTO))
        .isInstanceOf(DuplicateEntityException.class);
  }

  @Test
  @DisplayName("Create Cart Item - NOT FOUND")
  void createCartItemThrowsNoSuchElementException() {

    when(cartService.getCartById(anyInt())).thenThrow(NoSuchElementException.class);

    Assertions.assertThatThrownBy(() -> sut.createCartItem(createCartItemRequestDTO))
        .isInstanceOf(NoSuchElementException.class);
  }

  @Test
  @DisplayName("Update Cart Item - SUCCESS")
  void updateCartItemSuccess() {

    when(cartItemRepository.findById(anyInt())).thenReturn(Optional.of(cartItem));

    CartItemRequestDTO returnedCartItem = sut.updateCartItem(updateCartItemRequestDTO);

    Assertions.assertThat(returnedCartItem).isNotNull();
  }

  @Test
  @DisplayName("Update Cart Item - NOT FOUND")
  void updateCartItemThrowsNoSuchElementException() {

    when(cartItemRepository.findById(anyInt())).thenReturn(Optional.empty());

    Assertions.assertThatThrownBy(() -> sut.updateCartItem(updateCartItemRequestDTO))
        .isInstanceOf(NoSuchElementException.class);
  }

  @Test
  @DisplayName("Delete Cart Item")
  void deleteCartItem() {
    sut.deleteCartItem(1);
    verify(cartItemRepository).deleteById(1);
  }
}
