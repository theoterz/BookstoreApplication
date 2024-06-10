package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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
    public ResponseEntity<Page<CartResponseDTO>> getAllCarts(Pageable pageable) {

        Page<CartResponseDTO> carts = cartService.getAllCarts(pageable);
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

    @PostMapping
    public ResponseEntity<CartRequestDTO> createCart(@Validated(OnCreate.class) @RequestBody CartRequestDTO cartDTO)
            throws DuplicateEntityException {

        CartRequestDTO newCart = cartService.createCart(cartDTO);

        return ResponseEntity
                .created(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(newCart.getCartId()).toUri())
                .body(newCart);
    }

    @PutMapping
    public ResponseEntity<CartRequestDTO> updateCart(@Validated(OnUpdate.class) @RequestBody CartRequestDTO cartDTO) {

        return ResponseEntity
                .ok()
                .body(cartService.updateCart(cartDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CartResponseDTO> deleteCart(@PathVariable int id) {

        cartService.deleteCart(id);

        return ResponseEntity.noContent().build();
    }
}
