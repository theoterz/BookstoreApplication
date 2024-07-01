package com.bookstore.repositorytests;

import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.CartItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Sql("/test-data.sql")
class CartItemRepositoryTests {

    @Autowired
    CartItemRepository cartItemRepository;

    @Test
    @DisplayName("Get Cart Items By Cart Id")
    void findCartItemsByCartId() {

        User user = User
                .builder()
                .userId(2)
                .username("user2")
                .email("user2@gmail.com")
                .favoriteBooks(Set.of())
                .build();

        Cart cart = Cart
                .builder()
                .cartId(2)
                .user(user)
                .createdAt(LocalDate.of(2024, 5, 30))
                .build();

        Genre genre = Genre
                .builder()
                .genreId(1)
                .name("Fantasy")
                .build();

        Book book = Book
                .builder()
                .bookId(1)
                .title("The Green Mile")
                .author("Stephen King")
                .price(13.0)
                .available(true)
                .genre(genre)
                .isbn("9780452278905")
                .publicationYear(LocalDate.of(1996, 1, 1))
                .favoriteBy(Set.of())
                .build();

        List<CartItem> expectedList = List.of(
                CartItem
                        .builder()
                        .cartItemId(3)
                        .cart(cart)
                        .book(book)
                        .quantity(1)
                        .totalPrice(13.0)
                        .build()
        );

        List<CartItem> fetchedList = cartItemRepository.findByCartCartId(2);

        assertEquals(expectedList.size(), fetchedList.size());
        for(int i =0; i < fetchedList.size(); i++) {
            var fetchedListItem = fetchedList.get(i);
            var expectedListItem = expectedList.get(i);

            assertEquals(expectedListItem.getCartItemId(), fetchedListItem.getCartItemId());
            assertEquals(expectedListItem.getCart().getCartId(), fetchedListItem.getCart().getCartId());
            assertEquals(expectedListItem.getBook().getBookId(), fetchedListItem.getBook().getBookId());
        }
    }

    @Test
    @DisplayName("Cart Id - Book Id combination - FOUND")
    void CartIdBookIdCombinationFound() {

        assertTrue(cartItemRepository.existsByCartCartIdAndBookBookId(1, 1));
    }

    @Test
    @DisplayName("Cart Id - Book Id combination - NOT FOUND")
    void CartIdBookIdCombinationNotFound() {

        assertFalse(cartItemRepository.existsByCartCartIdAndBookBookId(1, 3));
    }

    @Test
    @DisplayName("Find All DTOs")
    void findAllDTOs() {
        List<CartItemResponseDTO> fetchedList = cartItemRepository.findAllDTOs();

        assertEquals(3, fetchedList.size());
    }

    @Test
    @DisplayName("Find CartItemDTOs By Cart Id")
    void findCartItemDTOsByCartId() {

        List<CartItemResponseDTO> expectedList = List.of(
                new CartItemResponseDTO(1, 1, "The Green Mile", 3, 39.0),
                new CartItemResponseDTO(2, 1, "The Lord of the Rings", 2, 40.0)
        );

        List<CartItemResponseDTO> fetchedList = cartItemRepository.findCartItemDTOsByCartId(1);

        assertEquals(expectedList, fetchedList);
    }

    @Test
    @DisplayName("Find CartItemDTOs By User Id")
    void findCartItemDTOsByUserId() {

        List<CartItemResponseDTO> expectedList = List.of(
                new CartItemResponseDTO(1, 1, "The Green Mile", 3, 39.0),
                new CartItemResponseDTO(2, 1, "The Lord of the Rings", 2, 40.0)
        );

        List<CartItemResponseDTO> fetchedList = cartItemRepository.findCartItemByUserId(1);

        assertEquals(expectedList, fetchedList);
    }
}
