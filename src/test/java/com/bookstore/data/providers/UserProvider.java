package com.bookstore.data.providers;

import com.bookstore.enums.Role;
import com.bookstore.models.entities.User;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;
import net.datafaker.providers.base.Text;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Set;

public class UserProvider extends AbstractProvider<BaseProviders> {

    public UserProvider(BaseProviders faker) {
        super(faker);
    }

    public User generateUser() {

        return User
                .builder()
                .username(faker.name().name())
                .password(generatePassword())
                .email(faker.internet().emailAddress())
                .role(Role.USER)
                .favoriteBooks(Set.of())
                .build();
    }

    private String generatePassword() {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        String password = faker.text().text(Text.TextSymbolsBuilder.builder()
                .len(12) // Length of the password
                .with(Text.EN_LOWERCASE, 2) // At least 2 uppercase letters
                .with(Text.DIGITS, 3) // At least 3 digits
                .build());

        return passwordEncoder.encode(password);
    }
}
