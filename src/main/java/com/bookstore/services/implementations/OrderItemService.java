package com.bookstore.services.implementations;

import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;
import com.bookstore.models.entities.OrderItem;
import com.bookstore.repositories.OrderItemRepository;
import com.bookstore.services.interfaces.IOrderItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class OrderItemService implements IOrderItemService {

    private final OrderItemRepository orderItemRepository;

    public OrderItemService(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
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
