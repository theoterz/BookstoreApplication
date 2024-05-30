package com.bookstore.controllers;

import com.bookstore.models.dtos.CartDTO;
import com.bookstore.models.dtos.CartItemViewDTO;
import com.bookstore.models.dtos.CartViewDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.validation.annotation.Validated;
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
    public List<CartViewDTO> getAllCarts() {

        List<CartViewDTO> carts = cartService.getAllCarts();
        List<CartItemViewDTO> cartItems = cartItemService.getAllCartItemDTOs();

        for(CartViewDTO cart: carts) {
            cartItemService.mapCartItemsToCarts(cart, cartItems);
        }

        return carts;
    }

    @GetMapping("/user")
    public List<CartViewDTO> getCartsByUserId(@RequestParam int userId) {

        List<CartViewDTO> carts = cartService.getCartsByUserId(userId);
        List<CartItemViewDTO> cartItems = cartItemService.getCartItemDTOsByUserId(userId);

        for (CartViewDTO cart: carts) {
            cartItemService.mapCartItemsToCarts(cart, cartItems);
        }

        return carts;
    }

    @GetMapping("/{id}")
    public CartViewDTO getCartById(@PathVariable int id) {

        CartViewDTO cart = cartService.getCartDTOById(id);
        cart.setCartItems(cartItemService.getCartItemDTOsByCartId(id));

        return  cart;
    }

    @PostMapping
    public CartDTO createCart(@Validated(OnCreate.class) @RequestBody CartDTO cartDTO) {
        return  cartService.createCart(cartDTO);
    }

    @PutMapping
    public CartDTO updateCart(@Validated(OnUpdate.class) @RequestBody CartDTO cartDTO) {
        return  cartService.updateCart(cartDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteCart(@PathVariable int id) {
        cartService.deleteCart(id);
    }
}
