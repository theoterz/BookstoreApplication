package com.bookstore.services.implementations;

import com.bookstore.enums.Status;
import com.bookstore.models.dtos.OrderDTO;
import com.bookstore.models.dtos.OrderItemViewDTO;
import com.bookstore.models.dtos.OrderViewDTO;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;
import com.bookstore.models.modelmappers.OrderItemMapper;
import com.bookstore.models.modelmappers.OrderMapper;
import com.bookstore.repositories.*;
import com.bookstore.services.interfaces.IOrderItemService;
import com.bookstore.services.interfaces.IOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService implements IOrderService {

    private final OrderMapper orderMapper;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final OrderItemMapper orderItemMapper;
    private final IOrderItemService orderItemService;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(OrderMapper orderMapper, CartRepository cartRepository, OrderRepository orderRepository, OrderItemMapper orderItemMapper, IOrderItemService orderItemService, CartItemRepository cartItemRepository, OrderItemRepository orderItemRepository) {
        this.orderMapper = orderMapper;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.orderItemMapper = orderItemMapper;
        this.orderItemService = orderItemService;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public List<OrderViewDTO> getAllOrders() {

        //Get orders
        List<OrderViewDTO> orders = orderRepository.findAll()
                .stream()
                .map(orderMapper::orderToOrderViewDTO)
                .toList();

        //Get order items
        List<OrderItemViewDTO> orderItems = orderItemRepository.findAll()
                .stream()
                .map(orderItemMapper::orderItemToOrderItemViewDTO)
                .toList();

        //Map order items to orders
        for(OrderViewDTO order: orders) {
            mapOrderItemsToOrder(order, orderItems);
        }

        return orders;
    }

    @Override
    public OrderViewDTO getOrderById(Integer orderId) {
        OrderViewDTO order = orderMapper.orderToOrderViewDTO(orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("No order found")));

        order.setOrderItems(orderItemRepository.findByOrderOrderId(orderId)
                .stream()
                .map(orderItemMapper::orderItemToOrderItemViewDTO)
                .toList());

        return order;
    }

    @Override
    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {

        //Fetch the cart items that belong to the cart with the current cart id
        List<CartItem> cartItems = cartItemRepository.findByCartCartId(orderDTO.getCartId());

        //Create and save the new order
        Order createdOrder = orderMapper.orderDTOToOrder(orderDTO);

        createdOrder.setUser(cartRepository.findById(orderDTO.getCartId())
                .orElseThrow(() -> new NoSuchElementException("No cart found")).getUser());
        createdOrder.setOrderDate(LocalDate.now());
        createdOrder.setStatus(Status.PROCESSING);

        orderRepository.save(createdOrder);

        //Create the order items and calculate the total price of the order
        double totalPrice = 0;
        for(CartItem cartItem: cartItems) {
            orderItemService.createOrderItem(cartItem, createdOrder);
            totalPrice += cartItem.getTotalPrice();
        }

        createdOrder.setTotalPrice(totalPrice);

        //Return the orderDTO
        return orderMapper.orderToOrderDTO(createdOrder);
    }

    @Override
    @Transactional
    public OrderDTO updateOrder(OrderDTO orderDTO) {

        Order fetchedOrder = orderRepository.findById(orderDTO.getOrderId())
                .orElseThrow(() -> new NoSuchElementException("Order not found"));

        fetchedOrder.setStatus(orderDTO.getStatus());
        fetchedOrder.setBillingAddress(orderDTO.getBillingAddress());
        fetchedOrder.setShippingAddress(orderDTO.getShippingAddress());

        return orderMapper.orderToOrderDTO(fetchedOrder);
    }

    @Override
    public void deleteOrder(int orderId) {
        orderRepository.deleteById(orderId);
    }

    private void mapOrderItemsToOrder(OrderViewDTO order, List<OrderItemViewDTO> orderItems) {
         order.setOrderItems(orderItems
                 .stream()
                 .filter(orderItem -> orderItem.getOrderId().equals(order.getOrderId()))
                 .toList());
    }
}
