package com.bookstore.models.dtos.requestdtos;

import com.bookstore.enums.Status;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDTO {

    @Null(groups = OnCreate.class, message = "Order id shouldn't be provided when placing an order.")
    @NotNull(groups = OnUpdate.class, message = "Order id required when editing an order.")
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "Order id should be a positive integer.")
    private Integer orderId;

    @NotNull(groups = OnCreate.class, message = "Cart id should be provided when placing an order.")
    @Null(groups = OnUpdate.class, message = "Cart id shouldn't be provided when editing an order.")
    @Positive(groups = {OnCreate.class, OnUpdate.class}, message = "Cart id should be a positive integer.")
    private Integer cartId;

    @Null(groups = OnCreate.class, message = "The order status should by null on order placement.")
    @NotNull(groups = OnUpdate.class, message = "The order status should be provided when editing an order.")
    private Status status;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "Billing address is required.")
    private String billingAddress;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "Shipping address is required.")
    private String shippingAddress;

}
