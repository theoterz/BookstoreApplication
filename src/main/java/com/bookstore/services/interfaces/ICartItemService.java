package com.bookstore.services.interfaces;


import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.CartItem;

import java.util.List;

public interface ICartItemService {

    List<CartItemResponseDTO> getAllCartItemDTOs();
    List<CartItem> getCartItemsByCartId(int cartId);
    List<CartItemResponseDTO> getCartItemDTOsByCartId(int cartId);
    List<CartItemResponseDTO> getCartItemDTOsByUserId(int userId);
    CartItemRequestDTO createCartItem(CartItemRequestDTO cartItemDTO) throws DuplicateEntityException;
    CartItemRequestDTO updateCartItem(CartItemRequestDTO cartItemDTO);
    void deleteCartItem(int cartItemId);
    void mapCartItemsToCarts(CartResponseDTO cartViewDTO, List<CartItemResponseDTO> cartItems);
}
