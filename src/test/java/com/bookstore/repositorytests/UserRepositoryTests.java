package com.bookstore.repositorytests;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.models.entities.User;
import com.bookstore.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    private User user;
    private final CustomFaker faker = new CustomFaker();

    @BeforeEach
    void setUp() {

        user = userRepository.save(faker.user().generateUser());
    }

    @Test
    @DisplayName("Exists By Email")
    void existsByEmail() {
        assertTrue(userRepository.existsByEmail(user.getEmail()));
    }

    @Test
    @DisplayName("Exists By Email - FALSE")
    void existsByEmailFalse() {
        userRepository.delete(user);
        assertFalse(userRepository.existsByEmail(user.getEmail()));
    }

    @Test
    @DisplayName("Exists By Username")
    void existsByUsername() {
        assertTrue(userRepository.existsByUsername(user.getUsername()));
    }

    @Test
    @DisplayName("Exists By Username - FALSE")
    void existsByUsernameFalse() {
        userRepository.delete(user);
        assertFalse(userRepository.existsByUsername(user.getUsername()));
    }

    @Test
    @DisplayName("Find By Username")
    void findByUsername() {
        var fetchedUser = userRepository.findByUsername(user.getUsername());
        assertTrue(fetchedUser.isPresent());
    }

    @Test
    @DisplayName("Find By Username - NOT FOUND")
    void findByUsernameNotFound() {
        userRepository.delete(user);
        var fetchedUser = userRepository.findByUsername(user.getUsername());
        assertTrue(fetchedUser.isEmpty());
    }
}
