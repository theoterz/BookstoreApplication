package com.bookstore.services.implementations;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.CartRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.CartMapper;
import com.bookstore.repositories.CartRepository;
import com.bookstore.services.interfaces.ICartService;
import com.bookstore.services.interfaces.IUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.NoSuchElementException;

@Service
public class CartService implements ICartService {

    private final CartMapper cartMapper;
    private final IUserService userService;
    private final CartRepository cartRepository;

    public CartService(CartMapper cartMapper, IUserService userService, CartRepository cartRepository) {
        this.cartMapper = cartMapper;
        this.userService = userService;
        this.cartRepository = cartRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CartResponseDTO> getAllCarts(Pageable pageable) {
        return cartRepository.findAll(pageable).map(cartMapper::cartToCartResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getCartByUserId(Integer userId) {
        return cartMapper.cartToCartResponseDTO(cartRepository.findByUserUserId(userId));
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
    public CartRequestDTO createCart(CartRequestDTO cartDTO) throws DuplicateEntityException {

        if (cartRepository.existsByUserUserId(cartDTO.getUserId()))
            throw new DuplicateEntityException(ErrorMessages.CART_USER_ASSIGNMENT);

        User user =  userService.getUserById(cartDTO.getUserId());

        Cart cart = cartMapper.cartRequestDTOToCart(cartDTO);

        cart.setUser(user);
        cart.setCreatedAt(LocalDate.now());

        return cartMapper.cartToCartRequestDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartRequestDTO updateCart(CartRequestDTO cartDTO) {

        Cart cart = cartRepository.findById(cartDTO.getCartId())
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.CART_NOT_FOUND));

        cart.setUser(userService.getUserById(cartDTO.getUserId()));

        return cartMapper.cartToCartRequestDTO(cart);
    }

    @Override
    @Transactional
    public void deleteCart(Integer cartId) {

        if (!cartRepository.existsById(cartId))
            throw new NoSuchElementException(ErrorMessages.CART_NOT_FOUND);

        cartRepository.deleteById(cartId);
    }
}
