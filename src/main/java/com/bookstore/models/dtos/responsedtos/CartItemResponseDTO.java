package com.bookstore.models.dtos.responsedtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemResponseDTO {

    private Integer cartItemId;
    private Integer cartId;
    private String bookTitle;
    private int quantity;
    private double totalPrice;
}
