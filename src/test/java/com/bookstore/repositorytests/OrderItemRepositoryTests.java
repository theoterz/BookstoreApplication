package com.bookstore.repositorytests;

import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.repositories.OrderItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Sql("/test-data.sql")
class OrderItemRepositoryTests {

    @Autowired
    private OrderItemRepository orderItemRepository;

    private OrderItemResponseDTO firstOrderItem;
    private OrderItemResponseDTO secondOrderItem;
    private OrderItemResponseDTO thirdOrderItem;

    @BeforeEach
    void setUp() {
        firstOrderItem = new OrderItemResponseDTO(1, 1, "The Green Mile", 1, 13.0);
        secondOrderItem = new OrderItemResponseDTO(2, 1, "The Lord of the Rings", 1, 20.0);
        thirdOrderItem = new OrderItemResponseDTO(3, 2, "The Lord of the Rings", 1, 20.0);
    }

    @Test
    @DisplayName("Get All Order Item DTOs")
    void getAllOrderItemDTOs() {

        List<OrderItemResponseDTO> expectedList = List.of(firstOrderItem, secondOrderItem, thirdOrderItem);

        var fetchedList = orderItemRepository.findAllDTOs();

        assertEquals(expectedList, fetchedList);
    }

    @Test
    @DisplayName("Get Order Item DTOs By Order Id")
    void getOrderItemDTOsByOrderId() {

        List<OrderItemResponseDTO> expectedList = List.of(firstOrderItem, secondOrderItem);

        var fetchedList = orderItemRepository.findDTOsByOrderId(1);

        assertEquals(expectedList, fetchedList);
    }
}
