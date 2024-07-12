package com.bookstore.repositorytests;

import com.bookstore.models.entities.Cart;
import com.bookstore.repositories.CartRepository;
import com.bookstore.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Sql("/test-data.sql")
class CartRepositoryTests{

    @Autowired
    UserRepository userRepository;

    @Autowired
    CartRepository cartRepository;

    @Test
    @DisplayName("Find Cart By User Id - FOUND")
    void findCartByUserIdSuccess() {

        var user = userRepository.findById(1);
        assertTrue(user.isPresent());

        //Execute methods
        Cart expectedCart = Cart
                .builder()
                .cartId(1)
                .user(user.get())
                .createdAt(LocalDate.of(2024, 5, 28))
                .build();

        var returnedCart = cartRepository.findByUserUsername(user.get().getUsername());

        //Assert results
        assertTrue(returnedCart.isPresent());
        assertEquals(expectedCart, returnedCart.get());
    }

    @Test
    @DisplayName("Find Cart By User Id - NOT FOUND")
    void findCartByUserIdNotFound() {

        var returnedCart = cartRepository.findByUserUsername("user200");

        assertTrue(returnedCart.isEmpty());
    }

    @Test
    @DisplayName("Cart Exists By User Id - TRUE")
    void cartExistsByUserIdTrue() {
        assertTrue(cartRepository.existsByUserUserId(1));
    }

    @Test
    @DisplayName("Cart Exists By User Id - FALSE")
    void cartExistsByUserIdFalse() {
        assertFalse(cartRepository.existsByUserUserId(3));
    }
}
