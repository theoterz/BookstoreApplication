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
public class CartItemRequestDTO {

    @Null(groups = OnCreate.class)
    @NotNull(groups = OnUpdate.class)
    @Positive(groups = {OnCreate.class, OnUpdate.class})
    private Integer cartItemId;

    @NotNull(groups = OnCreate.class)
    @Positive(groups = {OnCreate.class, OnUpdate.class})
    private int cartId;

    @NotNull(groups = OnCreate.class)
    @Null(groups = OnUpdate.class)
    @Positive(groups = OnCreate.class)
    private Integer bookId;

    @NotNull(groups = OnCreate.class)
    @Positive(groups = {OnCreate.class, OnUpdate.class})
    private int quantity;
}
