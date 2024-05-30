package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.OrderItemViewDTO;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;

import java.util.List;

public interface IOrderItemService {

    List<OrderItemViewDTO> getAllOrderItems();
    List<OrderItemViewDTO> getOrderItemDTOsByOrderId(int orderId);
    void createOrderItem(CartItem cartItem, Order order);
}
