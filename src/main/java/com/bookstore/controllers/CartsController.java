package com.bookstore.controllers;

import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.security.Authorized;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/carts")
public class CartsController {

    private final ICartService cartService;
    private final ICartItemService cartItemService;

    public CartsController(ICartService cartService, ICartItemService cartItemService) {
        this.cartService = cartService;
        this.cartItemService = cartItemService;
    }

    @GetMapping
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<List<CartResponseDTO>> getAllCarts() {

        List<CartResponseDTO> carts = cartService.getAllCarts();
        List<CartItemResponseDTO> cartItems = cartItemService.getAllCartItemDTOs();

        for(CartResponseDTO cart: carts) {
            cartItemService.mapCartItemsToCarts(cart, cartItems);
        }

        return ResponseEntity
                .ok()
                .body(carts);
    }

    @GetMapping("/user")
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<CartResponseDTO> getCartByUser(Principal principal) {

        CartResponseDTO cart = cartService.getCartDTOByUser(principal.getName());
        List<CartItemResponseDTO> cartItems = cartItemService.getCartItemDTOsByCartId(cart.getCartId());

        cart.setCartItems(cartItems);

        return ResponseEntity
                .ok()
                .body(cart);
    }

    @GetMapping("/{id}")
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<CartResponseDTO> getCartById(@PathVariable int id) {

        CartResponseDTO cart = cartService.getCartDTOById(id);
        cart.setCartItems(cartItemService.getCartItemDTOsByCartId(id));

        return ResponseEntity
                .ok()
                .body(cart);
    }
}
