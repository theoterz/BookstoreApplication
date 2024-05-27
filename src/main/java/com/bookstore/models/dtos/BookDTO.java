package com.bookstore.models.dtos;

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
public class BookDTO {

    @Null(groups = OnCreate.class)
    @NotNull(groups = OnUpdate.class)
    @Positive(groups = {OnCreate.class, OnUpdate.class})
    private Integer bookId;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    private String title;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    private String author;

    private String description;

    @Positive(groups = {OnCreate.class, OnUpdate.class})
    private double price;

    private boolean availability;

    @NotNull(groups = OnCreate.class)
    @Positive(groups = {OnCreate.class, OnUpdate.class})
    private int genreId;

    @Pattern(regexp = "\\d{13}", groups = {OnCreate.class, OnUpdate.class})
    private String isbn;

    private LocalDate publicationYear;

    private String publisher;
}
