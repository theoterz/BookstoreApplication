package com.bookstore.models.dtos.responsedtos;

import java.util.Set;

public record UserResponseDTO(
    int userId, String username, String email, Set<BookResponseDTO> favoriteBooks) {}
