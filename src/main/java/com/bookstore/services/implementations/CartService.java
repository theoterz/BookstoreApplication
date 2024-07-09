package com.bookstore.services.implementations;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.CartMapper;
import com.bookstore.repositories.CartRepository;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CartService implements ICartService {

    private final CartMapper cartMapper;
    private final CartRepository cartRepository;

    public CartService(CartMapper cartMapper, CartRepository cartRepository) {
        this.cartMapper = cartMapper;
        this.cartRepository = cartRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartResponseDTO> getAllCarts() {
        return cartRepository.findAll()
                .stream()
                .map(cartMapper::cartToCartResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getCartDTOByUser(String username) {

        return cartMapper.cartToCartResponseDTO(cartRepository.findByUserUsername(username)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.CART_NOT_FOUND)));
    }

    @Override
    @Transactional(readOnly = true)
    public Cart getCartByUser(String username) {

        return cartRepository.findByUserUsername(username)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.CART_NOT_FOUND));
    }

    @Override
    public Cart getCartById(Integer cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.CART_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getCartDTOById(Integer cartId) {
        return cartMapper.cartToCartResponseDTO(cartRepository.findById(cartId)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.CART_NOT_FOUND)));
    }

    @Override
    @Transactional
    public void createCart(User user) throws DuplicateEntityException {

        if (cartRepository.existsByUserUserId(user.getUserId()))
            throw new DuplicateEntityException(ErrorMessages.CART_USER_ASSIGNMENT);

        Cart cart = new Cart();

        cart.setUser(user);
        cart.setCreatedAt(LocalDate.now());

        cartRepository.save(cart);
    }
}
