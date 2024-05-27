package com.bookstore.models.dtos;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDTO {

    @Positive
    private Integer cartItemId;

    @Positive
    private int cartId;

    @Positive
    private int bookId;

    @Positive
    private int quantity;
}
