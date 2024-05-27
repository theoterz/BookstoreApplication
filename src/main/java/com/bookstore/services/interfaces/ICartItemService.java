package com.bookstore.services.interfaces;


import com.bookstore.models.dtos.CartItemDTO;

public interface ICartItemService {

    CartItemDTO createCartItem(CartItemDTO cartItemDTO);
    CartItemDTO updateCartItem(CartItemDTO cartItemDTO);
    void deleteCartItem(int cartItemId);
}
