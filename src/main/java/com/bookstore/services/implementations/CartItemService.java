package com.bookstore.services.implementations;


import com.bookstore.models.dtos.CartItemDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.modelmappers.CartItemMapper;
import com.bookstore.repositories.BookRepository;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.repositories.CartRepository;
import com.bookstore.services.interfaces.ICartItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class CartItemService implements ICartItemService {

    private final CartItemMapper cartItemMapper;
    private final BookRepository bookRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartItemService(CartItemMapper cartItemMapper, CartItemRepository cartItemRepository, BookRepository bookRepository, CartRepository cartRepository) {
        this.cartItemMapper = cartItemMapper;
        this.bookRepository = bookRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    @Transactional
    public CartItemDTO createCartItem(CartItemDTO cartItemDTO) {

        CartItem cartItem = cartItemMapper.cartItemDTOToCartItem(cartItemDTO);

        cartItem.setCart(findCart(cartItemDTO.getCartId()));

        cartItem.setBook(findBook(cartItemDTO.getBookId()));

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        return cartItemMapper.cartItemToCartItemDTO(cartItemRepository.save(cartItem));
    }

    @Override
    @Transactional
    public CartItemDTO updateCartItem(CartItemDTO cartItemDTO) {

        CartItem cartItem = cartItemRepository.findById(cartItemDTO.getCartItemId())
                .orElseThrow(() -> new NoSuchElementException("Cart Item with id" + cartItemDTO.getCartItemId() + " not found"));

        cartItem.setCart(findCart(cartItemDTO.getCartId()));

        cartItem.setQuantity(cartItem.getQuantity());

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        return cartItemMapper.cartItemToCartItemDTO(cartItem);
    }

    @Override
    @Transactional
    public void deleteCartItem(int cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    private Cart findCart(int cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new NoSuchElementException("Cart with id " + cartId + " not found"));
    }

    private Book findBook(int bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book with id " + bookId + " not found"));
    }
}
