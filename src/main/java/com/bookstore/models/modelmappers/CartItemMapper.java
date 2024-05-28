package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.CartItemDTO;
import com.bookstore.models.dtos.CartItemViewDTO;
import com.bookstore.models.entities.CartItem;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CartItemMapper {

    @Mapping(source = "cart.cartId", target = "cartId")
    @Mapping(source = "book.title", target = "bookTitle")
    CartItemViewDTO cartItemToCartItemViewDTO(CartItem cartItem);

    CartItem cartItemDTOToCartItem(CartItemDTO cartItemDTO);

    @Mapping(source = "cart.cartId", target = "cartId")
    @Mapping(source = "book.bookId", target= "bookId")
    CartItemDTO cartItemToCartItemDTO(CartItem cartItem);
}
