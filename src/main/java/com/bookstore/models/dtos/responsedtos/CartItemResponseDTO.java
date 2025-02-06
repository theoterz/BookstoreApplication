package com.bookstore.models.dtos.responsedtos;

public record CartItemResponseDTO(
    int cartItemId, int cartId, String bookTitle, int quantity, double totalPrice) {}
