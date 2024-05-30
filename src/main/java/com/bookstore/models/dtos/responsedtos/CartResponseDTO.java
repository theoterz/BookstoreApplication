package com.bookstore.models.dtos.responsedtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartResponseDTO {

    private Integer cartId;
    private String userId;
    private LocalDate createdAt;
    private List<CartItemResponseDTO> cartItems;
}
