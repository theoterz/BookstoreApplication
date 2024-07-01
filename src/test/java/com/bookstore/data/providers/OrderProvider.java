package com.bookstore.data.providers;

import com.bookstore.enums.Status;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.entities.Order;
import com.bookstore.models.entities.User;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

public class OrderProvider extends AbstractProvider<BaseProviders> {

    public OrderProvider(BaseProviders faker) {
        super(faker);
    }

    public Order generateOrder(User user) {
        return Order
                .builder()
                .user(user)
                .orderDate(faker.date().birthdayLocalDate())
                .status(faker.options().option(Status.class))
                .shippingAddress(faker.address().streetAddress())
                .billingAddress(faker.address().streetAddress())
                .build();
    }

    public OrderRequestDTO generatePostRequest(int cartId) {
        return OrderRequestDTO
                .builder()
                .cartId(cartId)
                .shippingAddress(faker.address().streetAddress())
                .billingAddress(faker.address().streetAddress())
                .build();
    }

    public OrderRequestDTO generatePutRequest(int orderId) {
        return OrderRequestDTO
                .builder()
                .orderId(orderId)
                .status(faker.options().option(Status.class))
                .shippingAddress(faker.address().streetAddress())
                .billingAddress(faker.address().streetAddress())
                .build();
    }
}
