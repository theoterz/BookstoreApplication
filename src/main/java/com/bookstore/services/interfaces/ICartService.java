package com.bookstore.services.interfaces;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.User;

import java.util.List;

public interface ICartService {

    List<CartResponseDTO> getAllCarts();
    CartResponseDTO getCartDTOByUser(String username);
    Cart getCartByUser(String username);
    Cart getCartById(Integer cartId);
    CartResponseDTO getCartDTOById(Integer cartId);
    void createCart(User user) throws DuplicateEntityException;
}
