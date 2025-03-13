package com.bookstore.servicetests;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.OrderItemRepository;
import com.bookstore.services.implementations.OrderItemService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderItemServiceTests {

  @InjectMocks
  private OrderItemService sut;

  @Mock
  private OrderItemRepository orderItemRepository;

  private List<OrderItemResponseDTO> orderItems;

  @BeforeEach
  void setUp() {

    sut = new OrderItemService(orderItemRepository);

    OrderItemResponseDTO orderItem = new OrderItemResponseDTO(1, 1, "Book Title", 3, 15.00);
    orderItems = List.of(orderItem);
  }

  @Test
  @DisplayName("Get All Order Items")
  void getAllOrderItems() {

    doReturn(orderItems).when(orderItemRepository).findAllDTOs();

    var fetchedOrderItems = sut.getAllOrderItems();

    assertNotNull(fetchedOrderItems);
  }

  @Test
  @DisplayName("Get Order Items By Order Id")
  void getOrderItemsByOrderId() {

    doReturn((orderItems)).when(orderItemRepository).findDTOsByOrderId(1);

    var fetchedOrderItems = sut.getOrderItemDTOsByOrderId(1);

    assertNotNull(fetchedOrderItems);
  }

  @Test
  @DisplayName("Create Order Item")
  void createOrderItem() {

    Book book = mock(Book.class);

    CartItem cartItem = CartItem.builder().book(book).quantity(3).totalPrice(30.00).build();

    Order order = mock(Order.class);

    sut.createOrderItem(cartItem, order);

    verify(orderItemRepository).save(any(OrderItem.class));
  }
}
