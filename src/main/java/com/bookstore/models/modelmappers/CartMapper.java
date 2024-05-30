package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.requestdtos.CartRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CartMapper {

    @Mapping(source = "user.userId", target = "userId")
    CartResponseDTO cartToCartResponseDTO(Cart cart);

    Cart cartRequestDTOToCart(CartRequestDTO cartDTO);

    @Mapping(source = "user.userId", target = "userId")
    CartRequestDTO cartToCartRequestDTO(Cart cart);
}
