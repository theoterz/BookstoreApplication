package com.bookstore.models.dtos.responsedtos;

public record OrderItemResponseDTO(
    int orderItemId, int orderId, String bookTitle, int quantity, double totalPrice) {}
