package com.bookstore.models.dtos.requestdtos;

import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartRequestDTO {

    @Null(groups = OnCreate.class, message = ErrorMessages.CART_ID_NOT_REQUIRED)
    @NotNull(groups = OnUpdate.class, message = ErrorMessages.CART_ID_REQUIRED)
    @Positive(groups = OnUpdate.class, message = ErrorMessages.CART_ID_POSITIVE)
    private Integer cartId;

    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.USER_ID_POSITIVE)
    private int userId;
}
