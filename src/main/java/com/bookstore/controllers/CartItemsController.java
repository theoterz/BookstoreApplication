package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.Authorized;
import com.bookstore.services.interfaces.ICartItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;

@RestController
@RequestMapping("/cart-items")
public class CartItemsController {

    private final ICartItemService cartItemService;

    public CartItemsController(ICartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @PostMapping
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<CartItemRequestDTO> createCartItem(@Validated(OnCreate.class) @RequestBody CartItemRequestDTO cartItemDTO,
                                                             Principal principal)
            throws DuplicateEntityException {

        CartItemRequestDTO newCartItem = cartItemService.createCartItem(cartItemDTO, principal.getName());

        return ResponseEntity
                .created(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(newCartItem.getCartItemId()).toUri())
                .body(newCartItem);
    }

    @PutMapping
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<CartItemRequestDTO> updateCartItem(@Validated(OnUpdate.class) @RequestBody CartItemRequestDTO cartItemDTO) {

        return ResponseEntity
                .ok()
                .body(cartItemService.updateCartItem(cartItemDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<CartItemResponseDTO> deleteCartItem(@PathVariable int id) {

        cartItemService.deleteCartItem(id);

        return ResponseEntity.noContent().build();
    }
}
