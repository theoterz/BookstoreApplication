package com.bookstore.models.dtos.responsedtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookResponseDTO {

    private Integer bookId;
    private String title;
    private String author;
    private String description;
    private double price;
    private boolean availability;
    private String genreName;
}
