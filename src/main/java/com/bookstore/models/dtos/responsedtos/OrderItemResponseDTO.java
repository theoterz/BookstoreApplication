package com.bookstore.models.dtos.responsedtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemResponseDTO {

    private Integer orderItemId;
    private Integer orderId;
    private String bookTitle;
    private int quantity;
    private double totalPrice;
}
