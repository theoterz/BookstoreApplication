package com.bookstore.models.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookViewDTO {

    private Integer bookId;

    @NotBlank
    private String title;

    @NotBlank
    private String author;

    private String description;

    @Positive
    private double price;

    private boolean availability;

    @NotBlank
    private String genreName;

}
