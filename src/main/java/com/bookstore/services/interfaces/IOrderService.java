package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.OrderDTO;
import com.bookstore.models.dtos.OrderViewDTO;

import java.util.List;

public interface IOrderService {

    List<OrderViewDTO> getAllOrders();
    OrderViewDTO getOrderById(Integer orderId);
    OrderDTO createOrder(OrderDTO orderDTO);
    OrderDTO updateOrder(OrderDTO orderDTO);
    void deleteOrder(int orderId);
}
