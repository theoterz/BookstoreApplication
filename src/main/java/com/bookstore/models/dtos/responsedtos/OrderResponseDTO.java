package com.bookstore.models.dtos.responsedtos;

import com.bookstore.enums.Status;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponseDTO {
  private Integer orderId;
  private Integer userId;
  private LocalDate orderDate;
  private Status status;
  private double totalPrice;
  private String billingAddress;
  private String shippingAddress;
  private List<OrderItemResponseDTO> orderItems;
}
