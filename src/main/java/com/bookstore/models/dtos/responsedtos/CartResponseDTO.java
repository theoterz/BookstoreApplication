package com.bookstore.models.dtos.responsedtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CartResponseDTO {

    private Integer cartId;
    private int userId;
    private LocalDate createdAt;
    private List<CartItemResponseDTO> cartItems;
}
