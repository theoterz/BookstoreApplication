package com.bookstore.models.dtos.requestdtos;

import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenreRequestDTO {

  @Null(
      groups = {OnCreate.class},
      message = ErrorMessages.GENRE_ID_NOT_REQUIRED)
  @NotNull(
      groups = {OnUpdate.class},
      message = ErrorMessages.GENRE_ID_REQUIRED)
  @Positive(
      groups = {OnUpdate.class},
      message = ErrorMessages.GENRE_ID_POSITIVE)
  private Integer genreId;

  @NotBlank(
      groups = {OnCreate.class, OnUpdate.class},
      message = ErrorMessages.GENRE_NAME_REQUIRED)
  private String name;
}
