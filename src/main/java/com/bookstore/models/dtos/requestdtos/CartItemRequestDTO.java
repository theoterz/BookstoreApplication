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
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CartItemRequestDTO {

    @Null(groups = OnCreate.class, message = ErrorMessages.CART_ITEM_ID_REQUIRED)
    @NotNull(groups = OnUpdate.class, message = ErrorMessages.CART_ITEM_ID_NOT_REQUIRED)
    @Positive(groups = OnUpdate.class, message = ErrorMessages.CART_ITEM_ID_POSITIVE)
    private Integer cartItemId;

    @NotNull(groups = OnCreate.class, message = ErrorMessages.CART_ID_REQUIRED)
    @Null(groups = OnUpdate.class, message = ErrorMessages.CART_ID_NOT_REQUIRED)
    @Positive(groups = OnCreate.class, message = ErrorMessages.CART_ID_POSITIVE)
    private Integer cartId;

    @NotNull(groups = OnCreate.class, message = ErrorMessages.BOOK_ID_REQUIRED)
    @Null(groups = OnUpdate.class, message = ErrorMessages.BOOK_ID_NOT_REQUIRED)
    @Positive(groups = OnCreate.class, message = ErrorMessages.BOOK_ID_POSITIVE)
    private Integer bookId;

    @NotNull(groups = OnCreate.class, message = ErrorMessages.REQUIRED_QUANTITY)
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = ErrorMessages.POSITIVE_QUANTITY)
    private Integer quantity;
}
