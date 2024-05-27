package com.bookstore.services.implementations;


import com.bookstore.models.EntityMapper;
import com.bookstore.models.dtos.CartItemDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.repositories.BookRepository;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.repositories.CartRepository;
import com.bookstore.services.interfaces.ICartItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class CartItemService implements ICartItemService {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final CartRepository cartRepository;

    public CartItemService(CartItemRepository cartItemRepository, BookRepository bookRepository, CartRepository cartRepository) {
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.cartRepository = cartRepository;
    }

    @Override
    @Transactional
    public CartItemDTO createCartItem(CartItemDTO cartItemDTO) {

        CartItem cartItem = EntityMapper.INSTANCE.cartItemDTOToCartItem(cartItemDTO);

        cartItem.setCart(findCart(cartItemDTO.getCartId()));

        cartItem.setBook(findBook(cartItemDTO.getBookId()));

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        return EntityMapper.INSTANCE.cartItemToCartItemDTO(cartItemRepository.save(cartItem));
    }

    @Override
    @Transactional
    public CartItemDTO updateCartItem(CartItemDTO cartItemDTO) {

        CartItem cartItem = cartItemRepository.findById(cartItemDTO.getCartItemId())
                .orElseThrow(() -> new NoSuchElementException("Cart Item with id" + cartItemDTO.getCartItemId() + " not found"));

        cartItem.setCart(findCart(cartItemDTO.getCartId()));

        cartItem.setQuantity(cartItem.getQuantity());

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        return EntityMapper.INSTANCE.cartItemToCartItemDTO(cartItem);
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
