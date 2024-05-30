package com.bookstore.models.dtos.requestdtos;

import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartRequestDTO {

    @Null(groups = OnCreate.class, message = "Cart id shouldn't be provided when creating a cart.")
    @NotNull(groups = OnUpdate.class, message = "A cart id is required when editing a cart.")
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "Cart id should always be a positive integer.")
    private Integer cartId;

    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "User id should always be a positive integer.")
    private int userId;
}
