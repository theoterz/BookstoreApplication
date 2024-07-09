package com.bookstore.services.implementations;

import com.bookstore.enums.Status;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;
import com.bookstore.models.modelmappers.OrderMapper;
import com.bookstore.repositories.*;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import com.bookstore.services.interfaces.IOrderItemService;
import com.bookstore.services.interfaces.IOrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    public Page<OrderResponseDTO> getAllOrders(Pageable pageable) {

        //Get orders
        Page<OrderResponseDTO> orders = orderRepository.findAll(pageable).map(orderMapper::orderToOrderResponseDTO);

        //Get order items
        List<OrderItemResponseDTO> orderItems = orderItemService.getAllOrderItems();

        //Map order items to orders
        for(OrderResponseDTO order: orders) {
            mapOrderItemsToOrder(order, orderItems);
        }

        return orders;
    }

    @Override
    public Page<OrderResponseDTO> getOrdersByUser(Pageable pageable, String username) {

        Page<OrderResponseDTO> orders = orderRepository.findByUserUsername(pageable, username).map(orderMapper::orderToOrderResponseDTO);

        orders.forEach(orderResponseDTO ->
                orderResponseDTO.setOrderItems(orderItemService.getOrderItemDTOsByOrderId(orderResponseDTO.getOrderId())));

        return orders;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Integer orderId) {
        OrderResponseDTO order = orderMapper.orderToOrderResponseDTO(orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.ORDER_NOT_FOUND)));

        order.setOrderItems(orderItemService.getOrderItemDTOsByOrderId(orderId));

        return order;
    }

    @Override
    @Transactional
    public OrderRequestDTO createOrder(OrderRequestDTO orderDTO, String username) throws NoEntityInListException {

        Cart cart = cartService.getCartByUser(username);

        //Fetch the cart items that belong to the cart with the current cart id
        List<CartItem> cartItems = cartItemService.getCartItemsByCartId(cart.getCartId());
        if(cartItems.isEmpty())
            throw new NoEntityInListException(ErrorMessages.ORDER_EMPTY_CART_ITEM_LIST);

        //Create and save the new order
        Order createdOrder = orderMapper.orderRequestDTOToOrder(orderDTO);

        createdOrder.setUser(cart.getUser());
        createdOrder.setOrderDate(LocalDate.now());
        createdOrder.setStatus(Status.PROCESSING);

        orderRepository.save(createdOrder);

        //Create the order items, calculate the total price of the order and delete cart items
        double totalPrice = 0;
        for(CartItem cartItem: cartItems) {
            orderItemService.createOrderItem(cartItem, createdOrder);
            totalPrice += cartItem.getTotalPrice();
            cartItemService.deleteCartItem(cartItem.getCartItemId());
        }

        createdOrder.setTotalPrice(totalPrice);

        //Return the orderDTO
        return orderMapper.orderToOrderRequestDTO(createdOrder);
    }

    @Override
    @Transactional
    public OrderRequestDTO updateOrder(OrderRequestDTO orderDTO) {

        Order fetchedOrder = orderRepository.findById(orderDTO.getOrderId())
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.ORDER_NOT_FOUND));

        fetchedOrder.setStatus(orderDTO.getStatus());
        fetchedOrder.setBillingAddress(orderDTO.getBillingAddress());
        fetchedOrder.setShippingAddress(orderDTO.getShippingAddress());

        return orderMapper.orderToOrderRequestDTO(fetchedOrder);
    }

    @Override
    @Transactional
    public void deleteOrder(int orderId) {
        orderRepository.deleteById(orderId);
    }

    private void mapOrderItemsToOrder(OrderResponseDTO order, List<OrderItemResponseDTO> orderItems) {
         order.setOrderItems(orderItems
                 .stream()
                 .filter(orderItem -> orderItem.orderId() == order.getOrderId())
                 .toList());
    }
}
