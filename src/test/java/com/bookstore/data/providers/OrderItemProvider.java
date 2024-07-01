package com.bookstore.data.providers;

import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Order;
import com.bookstore.models.entities.OrderItem;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

public class OrderItemProvider extends AbstractProvider<BaseProviders> {

    public OrderItemProvider(BaseProviders faker) {
        super(faker);
    }

    public OrderItem generateOrderItem(Order order, Book book) {
        return OrderItem
                .builder()
                .order(order)
                .book(book)
                .quantity(faker.number().numberBetween(1, 10))
                .totalPrice(faker.number().randomDouble(2, 10L, 30L))
                .build();
    }
}
