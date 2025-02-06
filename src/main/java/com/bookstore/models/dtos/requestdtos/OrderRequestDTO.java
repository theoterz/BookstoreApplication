package com.bookstore.models.dtos.requestdtos;

import com.bookstore.enums.Status;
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
public class OrderRequestDTO {

  @Null(groups = OnCreate.class, message = ErrorMessages.ORDER_ID_NOT_REQUIRED)
  @NotNull(groups = OnUpdate.class, message = ErrorMessages.ORDER_ID_REQUIRED) @Positive(
      groups = {OnCreate.class, OnUpdate.class},
      message = ErrorMessages.ORDER_ID_POSITIVE)
  private Integer orderId;

  @NotNull(groups = OnCreate.class, message = ErrorMessages.CART_ID_REQUIRED) @Null(groups = OnUpdate.class, message = ErrorMessages.CART_ID_NOT_REQUIRED)
  @Positive(
      groups = {OnCreate.class, OnUpdate.class},
      message = ErrorMessages.CART_ID_POSITIVE)
  private Integer cartId;

  @Null(groups = OnCreate.class, message = ErrorMessages.ORDER_STATUS_NOT_REQUIRED)
  @NotNull(groups = OnUpdate.class, message = ErrorMessages.ORDER_STATUS_REQUIRED) private Status status;

  @NotBlank(
      groups = {OnCreate.class, OnUpdate.class},
      message = ErrorMessages.ORDER_BILLING_ADDRESS_REQUIRED)
  private String billingAddress;

  @NotBlank(
      groups = {OnCreate.class, OnUpdate.class},
      message = ErrorMessages.SHIPPING_ADDRESS_REQUIRED)
  private String shippingAddress;
}
