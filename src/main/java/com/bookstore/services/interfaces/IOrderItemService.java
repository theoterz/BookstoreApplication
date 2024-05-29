package com.bookstore.services.interfaces;

import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;

public interface IOrderItemService {
    void createOrderItem(CartItem cartItem, Order order);
}
