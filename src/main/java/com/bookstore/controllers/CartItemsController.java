package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.ICartItemService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart-items")
public class CartItemsController {

    private final ICartItemService cartItemService;

    public CartItemsController(ICartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @PostMapping
    public CartItemRequestDTO createCartItem(@Validated(OnCreate.class) @RequestBody CartItemRequestDTO cartItemDTO)
            throws DuplicateEntityException {
        return cartItemService.createCartItem(cartItemDTO);
    }

    @PutMapping
    public CartItemRequestDTO updateCartItem(@Validated(OnUpdate.class) @RequestBody CartItemRequestDTO cartItemDTO) {
        return cartItemService.updateCartItem(cartItemDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteCartItem(@PathVariable int id) {
        cartItemService.deleteCartItem(id);
    }
}
