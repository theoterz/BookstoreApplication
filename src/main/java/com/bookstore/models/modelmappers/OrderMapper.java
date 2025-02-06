package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.entities.Order;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface OrderMapper {

  @Mapping(source = "user.userId", target = "userId")
  OrderResponseDTO orderToOrderResponseDTO(Order order);

  Order orderRequestDTOToOrder(OrderRequestDTO orderDTO);

  OrderRequestDTO orderToOrderRequestDTO(Order order);
}
