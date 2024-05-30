package com.bookstore.models.dtos.requestdtos;

import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookRequestDTO {

    @Null(groups = OnCreate.class, message = "Book id shouldn't be provided when a book is created.")
    @NotNull(groups = OnUpdate.class, message = "A book id is required when editing a book.")
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "Book id should always be a positive integer.")
    private Integer bookId;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "Book title is required.")
    private String title;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "Author name is required.")
    private String author;

    private String description;

    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "The book price should always be a positive double")
    private double price;

    private boolean availability;

    @NotNull(groups = OnCreate.class, message = "Genre id is required.")
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "Genre id should always be a positive integer.")
    private int genreId;

    @Pattern(regexp = "\\d{13}", groups = {OnCreate.class, OnUpdate.class}, message = "The isbn value should always consist of 13 digits.")
    private String isbn;

    private LocalDate publicationYear;

    private String publisher;
}
