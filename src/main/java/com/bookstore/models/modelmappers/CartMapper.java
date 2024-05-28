package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.CartDTO;
import com.bookstore.models.dtos.CartViewDTO;
import com.bookstore.models.entities.Cart;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CartMapper {

    @Mapping(source = "user.userId", target = "userId")
    CartViewDTO cartToCartViewDTO(Cart cart);

    Cart cartDTOToCart(CartDTO cartDTO);

    @Mapping(source = "user.userId", target = "userId")
    CartDTO cartToCartDTO(Cart cart);
}
