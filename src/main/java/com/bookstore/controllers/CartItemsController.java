package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.ICartItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/cart-items")
public class CartItemsController {

    private final ICartItemService cartItemService;

    public CartItemsController(ICartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @PostMapping
    public ResponseEntity<CartItemRequestDTO> createCartItem(@Validated(OnCreate.class) @RequestBody CartItemRequestDTO cartItemDTO)
            throws DuplicateEntityException {

        CartItemRequestDTO newCartItem = cartItemService.createCartItem(cartItemDTO);

        return ResponseEntity
                .created(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(newCartItem.getCartItemId()).toUri())
                .body(newCartItem);
    }

    @PutMapping
    public ResponseEntity<CartItemRequestDTO> updateCartItem(@Validated(OnUpdate.class) @RequestBody CartItemRequestDTO cartItemDTO) {

        return ResponseEntity
                .ok()
                .body(cartItemService.updateCartItem(cartItemDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CartItemResponseDTO> deleteCartItem(@PathVariable int id) {

        cartItemService.deleteCartItem(id);

        return ResponseEntity.noContent().build();
    }
}
