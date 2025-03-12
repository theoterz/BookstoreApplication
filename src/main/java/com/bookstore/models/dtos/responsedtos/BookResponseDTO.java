package com.bookstore.models.dtos.responsedtos;

import java.io.Serializable;

public record BookResponseDTO(
    int bookId,
    String title,
    String author,
    String description,
    double price,
    boolean available,
    String genreName)
    implements Serializable {}
