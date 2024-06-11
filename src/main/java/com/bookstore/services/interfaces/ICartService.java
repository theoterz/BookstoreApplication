package com.bookstore.services.interfaces;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;

import java.util.List;

public interface ICartService {

    List<CartResponseDTO> getAllCarts();
    CartResponseDTO getCartByUserId(Integer userId);
    Cart getCartById(Integer cartId);
    CartResponseDTO getCartDTOById(Integer cartId);
    CartRequestDTO createCart(CartRequestDTO cartDTO) throws DuplicateEntityException;
    CartRequestDTO updateCart(CartRequestDTO cartDTO);
    void deleteCart(Integer cartId);
}
