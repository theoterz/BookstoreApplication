package com.bookstore.controllers;

import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.IOrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/orders")
public class OrdersController {

    private final IOrderService orderService;

    public OrdersController(IOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponseDTO>> getAllOrders(Pageable pageable) {
        return ResponseEntity
                .ok()
                .body(orderService.getAllOrders(pageable));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable int orderId) {
        return ResponseEntity
                .ok()
                .body(orderService.getOrderById(orderId));
    }

    @PostMapping
    public ResponseEntity<OrderRequestDTO> placeOrder(@Validated(OnCreate.class) @RequestBody OrderRequestDTO orderDTO)
            throws NoEntityInListException {

        OrderRequestDTO newOrder = orderService.createOrder(orderDTO);

        return ResponseEntity
                .created(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(newOrder.getOrderId()).toUri())
                .body(newOrder);
    }

    @PutMapping
    public ResponseEntity<OrderRequestDTO> updateOrder(@Validated(OnUpdate.class) @RequestBody OrderRequestDTO orderDTO) {
        return ResponseEntity
                .ok()
                .body(orderService.updateOrder(orderDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<OrderRequestDTO> deleteOrder(@PathVariable int id) {
        orderService.deleteOrder(id);

        return ResponseEntity.noContent().build();
    }
}
