package com.bookstore.models.dtos.responsedtos;

import lombok.Builder;

@Builder
public record CartItemResponseDTO(
    int cartItemId, int cartId, String bookTitle, int quantity, double totalPrice) {}
