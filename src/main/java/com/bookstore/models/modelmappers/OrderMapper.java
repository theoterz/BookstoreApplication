package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.OrderDTO;
import com.bookstore.models.dtos.OrderViewDTO;
import com.bookstore.models.entities.Order;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface OrderMapper {

    @Mapping(source = "user.userId", target = "userId")
    OrderViewDTO orderToOrderViewDTO(Order order);

    Order orderDTOToOrder(OrderDTO orderDTO);

    OrderDTO orderToOrderDTO(Order order);
}
