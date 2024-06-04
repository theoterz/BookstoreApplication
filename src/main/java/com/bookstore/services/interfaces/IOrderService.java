package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IOrderService {

    List<OrderResponseDTO> getAllOrders(Pageable pageable);
    OrderResponseDTO getOrderById(Integer orderId);
    OrderRequestDTO createOrder(OrderRequestDTO orderDTO);
    OrderRequestDTO updateOrder(OrderRequestDTO orderDTO);
    void deleteOrder(int orderId);
}
