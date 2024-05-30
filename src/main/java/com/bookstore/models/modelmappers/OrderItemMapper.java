package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.models.entities.OrderItem;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface OrderItemMapper {

    @Mapping(source = "order.orderId", target = "orderId")
    @Mapping(source = "book.title", target = "bookTitle")
    OrderItemResponseDTO orderItemToOrderItemResponseDTO(OrderItem orderItem);
}
