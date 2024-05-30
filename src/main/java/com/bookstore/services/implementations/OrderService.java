package com.bookstore.services.implementations;

import com.bookstore.enums.Status;
import com.bookstore.models.dtos.OrderDTO;
import com.bookstore.models.dtos.OrderItemViewDTO;
import com.bookstore.models.dtos.OrderViewDTO;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;
import com.bookstore.models.modelmappers.OrderMapper;
import com.bookstore.repositories.*;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import com.bookstore.services.interfaces.IOrderItemService;
import com.bookstore.services.interfaces.IOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService implements IOrderService {

    private final OrderMapper orderMapper;
    private final ICartService cartService;
    private final OrderRepository orderRepository;
    private final ICartItemService cartItemService;
    private final IOrderItemService orderItemService;

    public OrderService(OrderMapper orderMapper, ICartService cartService, ICartItemService cartItemService, OrderRepository orderRepository, IOrderItemService orderItemService) {
        this.orderMapper = orderMapper;
        this.cartService = cartService;
        this.cartItemService = cartItemService;
        this.orderRepository = orderRepository;
        this.orderItemService = orderItemService;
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
        List<OrderItemViewDTO> orderItems = orderItemService.getAllOrderItems();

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

        order.setOrderItems(orderItemService.getOrderItemDTOsByOrderId(orderId));

        return order;
    }

    @Override
    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {

        //Fetch the cart items that belong to the cart with the current cart id
        List<CartItem> cartItems = cartItemService.getCartItemsByCartId(orderDTO.getCartId());

        //Create and save the new order
        Order createdOrder = orderMapper.orderDTOToOrder(orderDTO);

        createdOrder.setUser(cartService.getCartById(orderDTO.getCartId()).getUser());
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
