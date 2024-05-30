package com.bookstore.services.implementations;

import com.bookstore.models.dtos.OrderItemViewDTO;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;
import com.bookstore.models.entities.OrderItem;
import com.bookstore.models.modelmappers.OrderItemMapper;
import com.bookstore.repositories.OrderItemRepository;
import com.bookstore.services.interfaces.IOrderItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class OrderItemService implements IOrderItemService {

    private final OrderItemMapper orderItemMapper;
    private final OrderItemRepository orderItemRepository;

    public OrderItemService(OrderItemMapper orderItemMapper, OrderItemRepository orderItemRepository) {
        this.orderItemMapper = orderItemMapper;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItemViewDTO> getAllOrderItems() {
        return orderItemRepository.findAll()
                .stream()
                .map(orderItemMapper::orderItemToOrderItemViewDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItemViewDTO> getOrderItemDTOsByOrderId(int orderId) {
        return orderItemRepository.findByOrderOrderId(orderId)
                .stream()
                .map(orderItemMapper::orderItemToOrderItemViewDTO)
                .toList();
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
