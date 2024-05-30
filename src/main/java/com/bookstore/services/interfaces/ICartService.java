package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.requestdtos.CartRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;

import java.util.List;

public interface ICartService {

    List<CartResponseDTO> getAllCarts();
    List<CartResponseDTO> getCartsByUserId(Integer userId);
    Cart getCartById(Integer cartId);
    CartResponseDTO getCartDTOById(Integer cartId);
    CartRequestDTO createCart(CartRequestDTO cartDTO);
    CartRequestDTO updateCart(CartRequestDTO cartDTO);
    void deleteCart(Integer cartId);
}
