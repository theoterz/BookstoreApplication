package com.bookstore.repositorytests;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.models.entities.User;
import com.bookstore.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class OrderRepositoryTests {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OrderRepository orderRepository;

    private final CustomFaker faker = new CustomFaker();
    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(faker.user().generateUser());

        orderRepository.saveAll(faker.collection(
                () -> faker.order().generateOrder(user))
                .len(3, 5)
                .generate());

    }

    @Test
    @DisplayName("Find Orders By User")
    void findOrdersByUser() {

        Pageable pageable = PageRequest.of(0, 3);

        var fetchedPage = orderRepository.findByUserUsername(pageable, user.getUsername());

        assertTrue(fetchedPage.hasContent());
    }
}
