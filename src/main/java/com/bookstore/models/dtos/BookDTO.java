package com.bookstore.models.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDTO {

    private Integer bookId;

    @NotBlank
    private String title;

    @NotBlank
    private String author;

    private String description;

    @Positive
    private double price;

    private boolean availability;

    @Positive
    private int genreId;

    @Pattern(regexp = "\\d{13}")
    private String isbn;

    private LocalDate publicationYear;

    private String publisher;
}
