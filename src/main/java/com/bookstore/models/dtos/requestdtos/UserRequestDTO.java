package com.bookstore.models.dtos.requestdtos;

import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRequestDTO {

    @Null(groups = OnCreate.class, message = ErrorMessages.USER_ID_NOT_REQUIRED)
    @NotNull(groups = OnUpdate.class, message = ErrorMessages.USER_ID_REQUIRED)
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.USER_ID_POSITIVE)
    private Integer userId;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.USER_USERNAME_REQUIRED)
    private String username;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    private String password;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.USER_EMAIL_REQUIRED)
    @Email(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.USER_EMAIL_FORMAT)
    private String email;
}
