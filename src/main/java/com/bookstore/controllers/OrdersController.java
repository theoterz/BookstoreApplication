package com.bookstore.controllers;

import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.annotations.IsAdmin;
import com.bookstore.security.annotations.IsUser;
import com.bookstore.services.interfaces.IOrderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Tag(name = "Orders")
@RequestMapping("/orders")
@SecurityRequirement(name = "oauth2")
public class OrdersController {

  private final IOrderService orderService;

  public OrdersController(IOrderService orderService) {
    this.orderService = orderService;
  }

  @IsAdmin
  @GetMapping
  public ResponseEntity<Page<OrderResponseDTO>> getAllOrders(Pageable pageable) {
    return ResponseEntity.ok().body(orderService.getAllOrders(pageable));
  }

  @IsUser
  @GetMapping("/{orderId}")
  public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable int orderId) {
    return ResponseEntity.ok().body(orderService.getOrderById(orderId));
  }

  @IsUser
  @PostMapping
  public ResponseEntity<OrderRequestDTO> placeOrder(
      @Validated(OnCreate.class) @RequestBody OrderRequestDTO orderDTO)
      throws NoEntityInListException {

    OrderRequestDTO newOrder = orderService.createOrder(orderDTO);

    return ResponseEntity.created(
            ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(newOrder.getOrderId())
                .toUri())
        .body(newOrder);
  }

  @IsAdmin
  @PutMapping
  public ResponseEntity<OrderRequestDTO> updateOrder(
      @Validated(OnUpdate.class) @RequestBody OrderRequestDTO orderDTO) {
    return ResponseEntity.ok().body(orderService.updateOrder(orderDTO));
  }

  @IsAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<OrderRequestDTO> deleteOrder(@PathVariable int id) {
    orderService.deleteOrder(id);

    return ResponseEntity.noContent().build();
  }
}
