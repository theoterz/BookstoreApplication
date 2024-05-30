package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.entities.CartItem;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CartItemMapper {

    @Mapping(source = "cart.cartId", target = "cartId")
    @Mapping(source = "book.title", target = "bookTitle")
    CartItemResponseDTO cartItemToCartItemResponseDTO(CartItem cartItem);

    CartItem cartItemRequestDTOToCartItem(CartItemRequestDTO cartItemDTO);

    @Mapping(source = "cart.cartId", target = "cartId")
    @Mapping(source = "book.bookId", target= "bookId")
    CartItemRequestDTO cartItemToCartItemRequestDTO(CartItem cartItem);
}
