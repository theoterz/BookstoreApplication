package com.bookstore.controllers;

import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<List<CartResponseDTO>> getAllCarts(Pageable pageable) {

        List<CartResponseDTO> carts = cartService.getAllCarts();
        List<CartItemResponseDTO> cartItems = cartItemService.getAllCartItemDTOs();

        for(CartResponseDTO cart: carts) {
            cartItemService.mapCartItemsToCarts(cart, cartItems);
        }

        return ResponseEntity
                .ok()
                .body(carts);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<CartResponseDTO> getCartByUserId(@PathVariable int userId) {

        CartResponseDTO cart = cartService.getCartByUserId(userId);
        List<CartItemResponseDTO> cartItems = cartItemService.getCartItemDTOsByUserId(userId);

        cart.setCartItems(cartItems);

        return ResponseEntity
                .ok()
                .body(cart);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartResponseDTO> getCartById(@PathVariable int id) {

        CartResponseDTO cart = cartService.getCartDTOById(id);
        cart.setCartItems(cartItemService.getCartItemDTOsByCartId(id));

        return ResponseEntity
                .ok()
                .body(cart);
    }
}
