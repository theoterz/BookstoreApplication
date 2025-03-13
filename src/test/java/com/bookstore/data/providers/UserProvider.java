package com.bookstore.data.providers;

import com.bookstore.models.entities.User;

import java.util.HashSet;
import java.util.Set;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

public class UserProvider extends AbstractProvider<BaseProviders> {

  public UserProvider(BaseProviders faker) {
    super(faker);
  }

  public User generateUser() {

    return User.builder()
        .username(faker.name().name())
        .email(faker.internet().emailAddress())
        .favoriteBooks(new HashSet<>())
        .build();
  }
}
