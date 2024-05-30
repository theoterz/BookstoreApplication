package com.bookstore.models.dtos.requestdtos;

import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequestDTO {

    @Null(groups = OnCreate.class, message = "User id should not be provided when creating a user.")
    @NotNull(groups = OnUpdate.class, message = "User id is required when editing a user.")
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "User id should always be a positive integer.")
    private Integer userId;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "A username is required.")
    private String username;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "An email is required.")
    @Email(groups = {OnCreate.class, OnUpdate.class}, message = "The email format is not correct.")
    private String email;
}
