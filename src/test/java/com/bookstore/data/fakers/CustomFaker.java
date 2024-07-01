package com.bookstore.data.fakers;

import com.bookstore.data.providers.*;
import net.datafaker.Faker;

public class CustomFaker extends Faker {

    public GenreProvider genre() {
        return getProvider(GenreProvider.class, GenreProvider::new, this);
    }

    public BookProvider bookProvider() {
        return getProvider(BookProvider.class, BookProvider::new, this);
    }

    public CartProvider cart() {
        return getProvider(CartProvider.class, CartProvider::new, this);
    }

    public CartItemProvider cartItem() {
        return getProvider(CartItemProvider.class, CartItemProvider::new, this);
    }

    public UserProvider user() {
        return getProvider(UserProvider.class, UserProvider::new, this);
    }

    public OrderProvider order() {
        return getProvider(OrderProvider.class, OrderProvider::new, this);
    }

    public OrderItemProvider orderItem() {
        return getProvider(OrderItemProvider.class, OrderItemProvider::new, this);
    }
}
