package com.bookstore.data.providers;

import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

public class CartItemProvider extends AbstractProvider<BaseProviders> {

  public CartItemProvider(BaseProviders faker) {
    super(faker);
  }

  public CartItem generateCartItem(Cart cart, Book book) {
    return CartItem.builder()
        .cart(cart)
        .book(book)
        .quantity(faker.number().numberBetween(1, 10))
        .totalPrice(faker.number().randomDouble(2, 10L, 30L))
        .build();
  }

  public CartItemRequestDTO generatePostRequestDTO(int cartId, int bookId) {
    return CartItemRequestDTO.builder()
        .cartId(cartId)
        .bookId(bookId)
        .quantity(faker.number().numberBetween(1, 10))
        .build();
  }

  public CartItemRequestDTO generatePutRequest(int cartItemId) {
    return CartItemRequestDTO.builder()
        .cartItemId(cartItemId)
        .quantity(faker.number().numberBetween(1, 10))
        .build();
  }

  public CartItemResponseDTO geneateCartItemResponseDTO()
  {
    return CartItemResponseDTO.builder()
            .cartItemId(faker.number().numberBetween(1, 99))
            .cartId(faker.number().numberBetween(1, 99))
            .bookTitle(faker.book().title())
            .quantity(faker.number().numberBetween(1, 10))
            .totalPrice(faker.number().randomDouble(2, 1, 100))
            .build();
  }
}
