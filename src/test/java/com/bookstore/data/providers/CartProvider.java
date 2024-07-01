package com.bookstore.data.providers;

import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

public class CartProvider extends AbstractProvider<BaseProviders> {

    public CartProvider(BaseProviders faker) {
        super(faker);
    }

    public Cart generateCart(User user) {
        return Cart
                .builder()
                .user(user)
                .createdAt(faker.date().birthdayLocalDate())
                .build();
    }
}
