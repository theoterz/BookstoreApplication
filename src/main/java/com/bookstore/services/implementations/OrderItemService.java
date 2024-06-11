package com.bookstore.services.implementations;

import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;
import com.bookstore.models.entities.OrderItem;
import com.bookstore.repositories.OrderItemRepository;
import com.bookstore.services.interfaces.IOrderItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class OrderItemService implements IOrderItemService {

    private final OrderItemRepository orderItemRepository;

    public OrderItemService(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItemResponseDTO> getAllOrderItems() {
        return orderItemRepository.findAllDTOs();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItemResponseDTO> getOrderItemDTOsByOrderId(int orderId) {
        return orderItemRepository.findDTOsByOrderId(orderId);
    }

    @Override
    @Transactional
    public void createOrderItem(CartItem cartItem, Order order) {

        orderItemRepository.save(OrderItem.builder()
                .order(order)
                .book(cartItem.getBook())
                .quantity(cartItem.getQuantity())
                .totalPrice(cartItem.getTotalPrice())
                .build());
    }
}
