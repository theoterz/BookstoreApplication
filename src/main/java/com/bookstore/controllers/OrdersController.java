package com.bookstore.controllers;

import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.Authorized;
import com.bookstore.services.interfaces.IOrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;

@RestController
@RequestMapping("/orders")
public class OrdersController {

    private final IOrderService orderService;

    public OrdersController(IOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<Page<OrderResponseDTO>> getAllOrders(Pageable pageable) {
        return ResponseEntity
                .ok()
                .body(orderService.getAllOrders(pageable));
    }

    @GetMapping("/{orderId}")
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable int orderId) {
        return ResponseEntity
                .ok()
                .body(orderService.getOrderById(orderId));
    }

    @GetMapping("/user")
    @PreAuthorize(Authorized.USER)
    public  ResponseEntity<Page<OrderResponseDTO>> getAllOrdersByUser(Pageable pageable, Principal principal) {
        return ResponseEntity
                .ok()
                .body(orderService.getOrdersByUser(pageable, principal.getName()));
    }

    @PostMapping
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<OrderRequestDTO> placeOrder(@Validated(OnCreate.class) @RequestBody OrderRequestDTO orderDTO,
                                                      Principal principal)
            throws NoEntityInListException {

        OrderRequestDTO newOrder = orderService.createOrder(orderDTO, principal.getName());

        return ResponseEntity
                .created(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(newOrder.getOrderId()).toUri())
                .body(newOrder);
    }

    @PutMapping
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<OrderRequestDTO> updateOrder(@Validated(OnUpdate.class) @RequestBody OrderRequestDTO orderDTO) {
        return ResponseEntity
                .ok()
                .body(orderService.updateOrder(orderDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<OrderRequestDTO> deleteOrder(@PathVariable int id) {
        orderService.deleteOrder(id);

        return ResponseEntity.noContent().build();
    }
}
