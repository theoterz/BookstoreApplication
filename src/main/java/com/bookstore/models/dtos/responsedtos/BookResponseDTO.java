package com.bookstore.models.dtos.responsedtos;

public record BookResponseDTO(int bookId, String title, String author, String description, double price,
                              boolean availability, String genreName) {
}
