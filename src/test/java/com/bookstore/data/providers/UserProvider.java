package com.bookstore.data.providers;

import com.bookstore.enums.Role;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.entities.User;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;
import net.datafaker.providers.base.Text;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashSet;
import java.util.Set;

public class UserProvider extends AbstractProvider<BaseProviders> {

    public UserProvider(BaseProviders faker) {
        super(faker);
    }

    public User generateUser() {

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        return User
                .builder()
                .username(faker.name().name())
                .password(passwordEncoder.encode(generatePassword()))
                .email(faker.internet().emailAddress())
                .role(Role.USER)
                .favoriteBooks(new HashSet<>())
                .build();
    }

    public UserResponseDTO generateUserResponseDTO() {
        return new UserResponseDTO(
                faker.random().nextInt(1, 100),
                faker.name().name(),
                faker.internet().emailAddress(),
                Set.of());
    }

    public UserRequestDTO generatePostRequest() {

        return UserRequestDTO
                .builder()
                .username(faker.name().name())
                .password(generatePassword())
                .email(faker.internet().emailAddress())
                .build();
    }

    public UserRequestDTO generatePutRequest(Integer userId) {
        return UserRequestDTO
                .builder()
                .userId(userId)
                .username(faker.name().name())
                .password(generatePassword())
                .email(faker.internet().emailAddress())
                .build();
    }

    private String generatePassword() {

        return faker.text().text(Text.TextSymbolsBuilder.builder()
                .len(12) // Length of the password
                .with(Text.EN_LOWERCASE, 2) // At least 2 uppercase letters
                .with(Text.DIGITS, 3) // At least 3 digits
                .build());
    }
}
