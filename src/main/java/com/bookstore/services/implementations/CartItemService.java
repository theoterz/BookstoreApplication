package com.bookstore.services.implementations;


import com.bookstore.models.dtos.CartItemDTO;
import com.bookstore.models.dtos.CartItemViewDTO;
import com.bookstore.models.dtos.CartViewDTO;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.modelmappers.CartItemMapper;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CartItemService implements ICartItemService {

    private final ICartService cartService;
    private final IBookService bookService;
    private final CartItemMapper cartItemMapper;
    private final CartItemRepository cartItemRepository;

    public CartItemService(ICartService cartService, CartItemMapper cartItemMapper, IBookService bookService, CartItemRepository cartItemRepository) {
        this.cartService = cartService;
        this.bookService = bookService;
        this.cartItemMapper = cartItemMapper;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItemViewDTO> getAllCartItemDTOs() {
        return cartItemRepository.
                findAll().stream().map(cartItemMapper::cartItemToCartItemViewDTO).toList();
    }

    @Override
    public List<CartItem> getCartItemsByCartId(int cartId) {
        return cartItemRepository.findByCartCartId(cartId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItemViewDTO> getCartItemDTOsByCartId(int cartId) {
        return cartItemRepository.findByCartCartId(cartId)
                .stream().map(cartItemMapper::cartItemToCartItemViewDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItemViewDTO> getCartItemDTOsByUserId(int userId) {
        return cartItemRepository.findByCartUserUserId(userId)
                .stream()
                .map(cartItemMapper::cartItemToCartItemViewDTO)
                .toList();
    }

    @Override
    @Transactional
    public CartItemDTO createCartItem(CartItemDTO cartItemDTO) {

        CartItem cartItem = cartItemMapper.cartItemDTOToCartItem(cartItemDTO);

        cartItem.setCart(cartService.getCartById(cartItemDTO.getCartId()));

        cartItem.setBook(bookService.getBookById(cartItemDTO.getBookId()));

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        return cartItemMapper.cartItemToCartItemDTO(cartItemRepository.save(cartItem));
    }

    @Override
    @Transactional
    public CartItemDTO updateCartItem(CartItemDTO cartItemDTO) {

        CartItem cartItem = cartItemRepository.findById(cartItemDTO.getCartItemId())
                .orElseThrow(() -> new NoSuchElementException("Cart Item with id" + cartItemDTO.getCartItemId() + " not found"));

        cartItem.setCart(cartService.getCartById(cartItemDTO.getCartId()));

        cartItem.setQuantity(cartItemDTO.getQuantity());

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        return cartItemMapper.cartItemToCartItemDTO(cartItem);
    }

    @Override
    @Transactional
    public void deleteCartItem(int cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    public void mapCartItemsToCarts(CartViewDTO cartViewDTO, List<CartItemViewDTO> cartItems) {
        cartViewDTO.setCartItems(
                cartItems
                        .stream()
                        .filter(cartItem -> cartItem.getCartId().equals(cartViewDTO.getCartId()))
                        .toList()
        );
    }
}
