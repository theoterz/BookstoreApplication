package com.bookstore.services.implementations;

import com.bookstore.models.dtos.CartDTO;
import com.bookstore.models.dtos.CartViewDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.CartMapper;
import com.bookstore.repositories.CartRepository;
import com.bookstore.services.interfaces.ICartService;
import com.bookstore.services.interfaces.IUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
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
    public List<CartViewDTO> getAllCarts() {
        return cartRepository.findAll().stream().map(cartMapper::cartToCartViewDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartViewDTO> getCartsByUserId(Integer userId) {
        return cartRepository.findByUserUserId(userId).stream().map(cartMapper::cartToCartViewDTO).toList();
    }

    @Override
    public Cart getCartById(Integer cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new NoSuchElementException("Cart with id " + " not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public CartViewDTO getCartDTOById(Integer cartId) {
        return cartMapper.cartToCartViewDTO(cartRepository.findById(cartId)
                .orElseThrow(() -> new NoSuchElementException("Cart with id " + " not found")));
    }

    @Override
    @Transactional
    public CartDTO createCart(CartDTO cartDTO) {

        User user =  userService.getUserById(cartDTO.getUserId());

        Cart cart = cartMapper.cartDTOToCart(cartDTO);

        cart.setUser(user);
        cart.setCreatedAt(LocalDate.now());

        return cartMapper.cartToCartDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartDTO updateCart(CartDTO cartDTO) {

        Cart cart = cartRepository.findById(cartDTO.getCartId())
                .orElseThrow(() -> new NoSuchElementException("Cart with id" + cartDTO.getCartId() +" not found"));

        cart.setUser(userService.getUserById(cartDTO.getUserId()));

        return cartMapper.cartToCartDTO(cart);
    }

    @Override
    @Transactional
    public void deleteCart(Integer cartId) {
        cartRepository.deleteById(cartId);
    }
}
