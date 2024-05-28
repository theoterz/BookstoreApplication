package com.bookstore.services.implementations;

import com.bookstore.models.dtos.CartDTO;
import com.bookstore.models.dtos.CartItemViewDTO;
import com.bookstore.models.dtos.CartViewDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.CartItemMapper;
import com.bookstore.models.modelmappers.CartMapper;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.repositories.CartRepository;
import com.bookstore.repositories.UserRepository;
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
    private final CartItemMapper cartItemMapper;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(CartMapper cartMapper, CartRepository cartRepository, CartItemMapper cartItemMapper, CartItemRepository cartItemRepository, UserRepository userRepository) {
        this.cartMapper = cartMapper;
        this.cartRepository = cartRepository;
        this.cartItemMapper = cartItemMapper;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartViewDTO> getAllCarts() {

        List<CartViewDTO> carts = cartRepository.findAll().stream().map(cartMapper::cartToCartViewDTO).toList();
        List<CartItemViewDTO> cartItems = cartItemRepository.
                findAll().stream().map(cartItemMapper::cartItemToCartItemViewDTO).toList();

        for(CartViewDTO cart: carts) {
            mapCartItemsToCarts(cart, cartItems);
        }

        return carts;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartViewDTO> getCartsByUserId(Integer userId) {


            List<CartViewDTO> carts = cartRepository.findByUserUserId(userId).stream().map(cartMapper::cartToCartViewDTO).toList();
            List<CartItemViewDTO> cartItems = cartItemRepository
                    .findByCartUserUserId(userId).stream().map(cartItemMapper::cartItemToCartItemViewDTO).toList();

            for(CartViewDTO cart: carts) {
                mapCartItemsToCarts(cart, cartItems);
        }
        return carts;
    }

    @Override
    @Transactional(readOnly = true)
    public CartViewDTO getCartById(Integer cartId) {
        CartViewDTO cart =  cartMapper.cartToCartViewDTO(cartRepository.findById(cartId)
                .orElseThrow(() -> new NoSuchElementException("Cart with id " + " not found")));

        cart.setCartItems(cartItemRepository.findByCartCartId(cartId)
                .stream().map(cartItemMapper::cartItemToCartItemViewDTO).toList());

        return cart;
    }

    @Override
    @Transactional
    public CartDTO createCart(CartDTO cartDTO) {

        User user =  userRepository.findById(cartDTO.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User with id" + cartDTO.getUserId() + " not found"));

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

        User user =  userRepository.findById(cartDTO.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User with id" + cartDTO.getUserId() + " not found"));


        cart.setUser(user);

        return cartMapper.cartToCartDTO(cart);
    }

    @Override
    @Transactional
    public void deleteCart(Integer cartId) {
        cartRepository.deleteById(cartId);
    }

    private void mapCartItemsToCarts(CartViewDTO cartViewDTO, List<CartItemViewDTO> cartItems) {
        cartViewDTO.setCartItems(
               cartItems
                       .stream()
                       .filter(cartItem -> cartItem.getCartId().equals(cartViewDTO.getCartId()))
                       .toList()
        );
    }
}
