package com.bookstore.models;

import com.bookstore.models.dtos.*;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EntityMapper{

    EntityMapper INSTANCE = Mappers.getMapper(EntityMapper.class);

    @Mapping(source = "genre.name", target = "genreName")
    BookViewDTO bookToBookViewDTO(Book book);

    Book bookDTOToBook(BookDTO bookDTO);

    @Mapping(source = "genre.genreId", target = "genreId")
    BookDTO bookToBookDTO(Book book);


    UserViewDTO userToUserViewDTO(User user);
    User userDTOToUser(UserDTO userDTO);
    UserDTO userToUserDTO(User user);

    @Mapping(source = "user.userId", target = "userId")
    CartViewDTO cartToCartViewDTO(Cart cart);

    Cart cartDTOToCart(CartDTO cartDTO);

    @Mapping(source = "user.userId", target = "userId")
    CartDTO cartToCartDTO(Cart cart);

    @Mapping(source = "cart.cartId", target = "cartId")
    @Mapping(source = "book.title", target = "bookTitle")
    CartItemViewDTO cartItemToCartItemViewDTO(CartItem cartItem);

    CartItem cartItemDTOToCartItem(CartItemDTO cartItemDTO);

    @Mapping(source = "cart.cartId", target = "cartId")
    @Mapping(source = "book.bookId", target= "bookId")
    CartItemDTO cartItemToCartItemDTO(CartItem cartItem);
}
