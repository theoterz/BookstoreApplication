package com.bookstore.servicetests;

import com.bookstore.enums.Status;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.entities.Order;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.OrderMapper;
import com.bookstore.models.modelmappers.OrderMapperImpl;
import com.bookstore.repositories.OrderRepository;
import com.bookstore.services.implementations.OrderService;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import com.bookstore.services.interfaces.IOrderItemService;
import com.bookstore.services.interfaces.IOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class OrderServiceTest {

    private IOrderService sut;

    OrderMapper orderMapper = new OrderMapperImpl();

    @MockBean
    private ICartService cartService;
    @MockBean
    private OrderRepository orderRepository;
    @MockBean
    private ICartItemService cartItemService;
    @MockBean
    private IOrderItemService orderItemService;

    private Order order;
    private OrderRequestDTO createOrderDto;
    private OrderRequestDTO updateOrderDto;
    private List<OrderItemResponseDTO> orderItems;

    @BeforeEach
    void setUp() {

        sut = new OrderService(orderMapper, cartService, cartItemService, orderRepository, orderItemService);

        User user = mock(User.class);

        order = Order
                .builder()
                .orderId(1)
                .user(user)
                .orderDate(LocalDate.now())
                .shippingAddress("Test Street 1")
                .billingAddress("Test Street 1")
                .build();

        createOrderDto = OrderRequestDTO
                .builder()
                .orderId(1)
                .cartId(1)
                .status(Status.PROCESSING)
                .billingAddress("Test Street 1")
                .shippingAddress("Test Street 1")
                .build();

        updateOrderDto = OrderRequestDTO
                .builder()
                .orderId(1)
                .status(Status.PROCESSING)
                .billingAddress("Test Street 1")
                .shippingAddress("Test Street 1")
                .build();

        orderItems = List.of(mock(OrderItemResponseDTO.class));
    }

    @Test
    @DisplayName("Get All Orders")
    void getAllOrders() {

        List<Order> orders = List.of(order);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> page = new PageImpl<>(orders, pageable, orders.size());

        doReturn(page).when(orderRepository).findAll(pageable);
        doReturn(orderItems).when(orderItemService).getAllOrderItems();

        Page<OrderResponseDTO> fetchedPage = sut.getAllOrders(pageable);

        assertTrue(fetchedPage.hasContent());
    }

    @Test
    @DisplayName("Get Order By Id - FOUND")
    void getOrderById() {

        doReturn(Optional.of(order)).when(orderRepository).findById(order.getOrderId());
        doReturn(orderItems).when(orderItemService).getOrderItemDTOsByOrderId(order.getOrderId());

        var fetchedOrder = sut.getOrderById(order.getOrderId());

        assertNotNull(fetchedOrder);
    }

    @Test
    @DisplayName("Get Order By Id - NOT FOUND")
    void getOrderByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(orderRepository).findById(1);

        assertThrows(NoSuchElementException.class, () ->
                sut.getOrderById(1), ErrorMessages.ORDER_NOT_FOUND);
    }

    @Test
    @DisplayName("Create Order")
    void createOrder() throws NoEntityInListException {

        List<CartItem> cartItems = List.of(mock(CartItem.class), mock(CartItem.class));
        doReturn(cartItems).when(cartItemService).getCartItemsByCartId(createOrderDto.getCartId());

        doReturn(mock(Cart.class)).when(cartService).getCartById(anyInt());
        doReturn(order).when(orderRepository).save(any());

        doNothing().when(orderItemService).createOrderItem(any(CartItem.class), any(Order.class));
        doNothing().when(cartItemService).deleteCartItem(anyInt());

        var createdOrder = sut.createOrder(createOrderDto);

        assertNotNull(createdOrder);
        verify(orderItemService, times(2)).createOrderItem(any(CartItem.class), any(Order.class));
        verify(cartItemService, times(2)).deleteCartItem(anyInt());
    }

    @Test
    @DisplayName("Create Order - EMPTY CART")
    void createOrderThrowsNoEntityInListException() {

        doReturn(List.of()).when(cartItemService).getCartItemsByCartId(createOrderDto.getCartId());

        assertThrows(NoEntityInListException.class, () ->
                sut.createOrder(createOrderDto), ErrorMessages.ORDER_EMPTY_CART_ITEM_LIST);
    }

    @Test
    @DisplayName("Update Order")
    void updateOrder() {

        doReturn(Optional.of(order)).when(orderRepository).findById(updateOrderDto.getOrderId());

        var updateOrder = sut.updateOrder(updateOrderDto);

        assertEquals(updateOrderDto, updateOrder);
    }

    @Test
    @DisplayName("Update Order - NOT FOUND")
    void updateOrderThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(orderRepository).findById(updateOrderDto.getOrderId());

        assertThrows(NoSuchElementException.class, () ->
                sut.updateOrder(updateOrderDto), ErrorMessages.ORDER_NOT_FOUND);
    }

    @Test
    @DisplayName("Delete Order")
    void deleteOrder() {
        sut.deleteOrder(order.getOrderId());
        verify(orderRepository).deleteById(order.getOrderId());
    }
}
