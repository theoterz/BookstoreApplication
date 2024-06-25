package com.bookstore.services.interfaces;

import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IOrderService {

    Page<OrderResponseDTO> getAllOrders(Pageable pageable);
    OrderResponseDTO getOrderById(Integer orderId);
    OrderRequestDTO createOrder(OrderRequestDTO orderDTO) throws NoEntityInListException;
    OrderRequestDTO updateOrder(OrderRequestDTO orderDTO);
    void deleteOrder(int orderId);
}
