package com.bookstore.models.dtos.requestdtos;

import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookRequestDTO {

    @Null(groups = OnCreate.class, message = ErrorMessages.BOOK_ID_NOT_REQUIRED)
    @NotNull(groups = OnUpdate.class, message = ErrorMessages.BOOK_ID_REQUIRED)
    @Positive(groups = OnUpdate.class, message = ErrorMessages.BOOK_ID_POSITIVE)
    private Integer bookId;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.BOOK_TITLE_REQUIRED)
    private String title;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.BOOK_AUTHOR_REQUIRED)
    private String author;

    private String description;

    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.BOOK_POSITIVE_PRICE)
    private double price;

    private boolean availability;

    @NotNull(groups = OnCreate.class, message = ErrorMessages.GENRE_ID_REQUIRED)
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.GENRE_ID_POSITIVE)
    private Integer genreId;

    @NotBlank(groups = OnCreate.class, message = ErrorMessages.BOOK_ISBN_REQUIRED)
    @Null(groups = OnUpdate.class, message = ErrorMessages.BOOK_ISBN_NOT_REQUIRED)
    @Pattern(regexp = "\\d{13}", groups = OnCreate.class, message = ErrorMessages.BOOK_ISBN_PATTERN)
    private String isbn;

    private LocalDate publicationYear;

    private String publisher;
}
