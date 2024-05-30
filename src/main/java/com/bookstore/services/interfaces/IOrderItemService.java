package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;

import java.util.List;

public interface IOrderItemService {

    List<OrderItemResponseDTO> getAllOrderItems();
    List<OrderItemResponseDTO> getOrderItemDTOsByOrderId(int orderId);
    void createOrderItem(CartItem cartItem, Order order);
}
