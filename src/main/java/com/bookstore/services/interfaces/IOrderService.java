package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;

import java.util.List;

public interface IOrderService {

    List<OrderResponseDTO> getAllOrders();
    OrderResponseDTO getOrderById(Integer orderId);
    OrderRequestDTO createOrder(OrderRequestDTO orderDTO);
    OrderRequestDTO updateOrder(OrderRequestDTO orderDTO);
    void deleteOrder(int orderId);
}
