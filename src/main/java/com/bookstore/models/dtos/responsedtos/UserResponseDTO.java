package com.bookstore.models.dtos.responsedtos;

import java.util.List;

public record UserResponseDTO (int userId, String username, String email, List<BookResponseDTO> favoriteBooks) {
}
