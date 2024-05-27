package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.CartDTO;
import com.bookstore.models.dtos.CartViewDTO;

import java.util.List;

public interface ICartService {

    List<CartViewDTO> getAllCarts();
    List<CartViewDTO> getCartsByUserId(Integer userId);
    CartViewDTO getCartById(Integer cartId);
    CartDTO createCart(CartDTO cartDTO);
    CartDTO updateCart(CartDTO cartDTO);
    void deleteCart(Integer cartId);
}
