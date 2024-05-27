package com.bookstore.controllers;

import com.bookstore.models.dtos.CartItemDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.ICartItemService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cartItems")
public class CartItemsController {

    private final ICartItemService cartItemService;

    public CartItemsController(ICartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @PostMapping
    public CartItemDTO createCartItem(@Validated(OnCreate.class) @RequestBody CartItemDTO cartItemDTO) {
        return cartItemService.createCartItem(cartItemDTO);
    }

    @PutMapping
    public CartItemDTO updateCartItem(@Validated(OnUpdate.class) @RequestBody CartItemDTO cartItemDTO) {
        return cartItemService.updateCartItem(cartItemDTO);
    }

    @DeleteMapping("/{cartItemId}")
    public void deleteCartItem(@PathVariable int cartItemId) {
        cartItemService.deleteCartItem(cartItemId);
    }
}
