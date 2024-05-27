package com.bookstore.models.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartViewDTO {

    private Integer cartId;
    private String userId;
    private LocalDate createdAt;
    private List<CartItemViewDTO> cartItems;
}
