package com.bookstore.controllers;

import com.bookstore.models.dtos.CartDTO;
import com.bookstore.models.dtos.CartViewDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/carts")
public class CartsController {

    private final ICartService cartService;

    public CartsController(ICartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public List<CartViewDTO> getAllCarts() {
        return cartService.getAllCarts();
    }

    @GetMapping("/user")
    public List<CartViewDTO> getCartsByUserId(@RequestParam int userId) {
        return cartService.getCartsByUserId(userId);
    }

    @GetMapping("/{id}")
    public CartViewDTO getCartById(@PathVariable int id) {
        return cartService.getCartById(id);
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
