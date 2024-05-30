package com.bookstore.services.interfaces;


import com.bookstore.models.dtos.CartItemDTO;
import com.bookstore.models.dtos.CartItemViewDTO;
import com.bookstore.models.dtos.CartViewDTO;
import com.bookstore.models.entities.CartItem;

import java.util.List;

public interface ICartItemService {

    List<CartItemViewDTO> getAllCartItemDTOs();
    List<CartItem> getCartItemsByCartId(int cartId);
    List<CartItemViewDTO> getCartItemDTOsByCartId(int cartId);
    List<CartItemViewDTO> getCartItemDTOsByUserId(int userId);
    CartItemDTO createCartItem(CartItemDTO cartItemDTO);
    CartItemDTO updateCartItem(CartItemDTO cartItemDTO);
    void deleteCartItem(int cartItemId);
    void mapCartItemsToCarts(CartViewDTO cartViewDTO, List<CartItemViewDTO> cartItems);
}
