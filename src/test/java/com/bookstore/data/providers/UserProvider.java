package com.bookstore.data.providers;

import com.bookstore.models.entities.User;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

import java.util.Set;

public class UserProvider extends AbstractProvider<BaseProviders> {

    public UserProvider(BaseProviders faker) {
        super(faker);
    }

    public User generateUser() {

        return User
                .builder()
                .username(faker.name().name())
                .email(faker.internet().emailAddress())
                .favoriteBooks(Set.of())
                .build();
    }
}
