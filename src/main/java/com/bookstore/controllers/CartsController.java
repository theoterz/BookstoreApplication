package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.CartRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.data.domain.Pageable;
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
    public List<CartResponseDTO> getAllCarts(@RequestParam(name = "page", required = false) Integer page,
                                             @RequestParam(name = "size", required = false) Integer size,
                                             @RequestParam(name = "sort", required = false) String sort,
                                             Pageable pageable) {

        List<CartResponseDTO> carts = cartService.getAllCarts(pageable);
        List<CartItemResponseDTO> cartItems = cartItemService.getAllCartItemDTOs();

        for(CartResponseDTO cart: carts) {
            cartItemService.mapCartItemsToCarts(cart, cartItems);
        }

        return carts;
    }

    @GetMapping("/user")
    public CartResponseDTO getCartByUserId(@RequestParam int userId) {

        CartResponseDTO cart = cartService.getCartByUserId(userId);
        List<CartItemResponseDTO> cartItems = cartItemService.getCartItemDTOsByUserId(userId);

        cart.setCartItems(cartItems);

        return cart;
    }

    @GetMapping("/{id}")
    public CartResponseDTO getCartById(@PathVariable int id) {

        CartResponseDTO cart = cartService.getCartDTOById(id);
        cart.setCartItems(cartItemService.getCartItemDTOsByCartId(id));

        return  cart;
    }

    @PostMapping
    public CartRequestDTO createCart(@Validated(OnCreate.class) @RequestBody CartRequestDTO cartDTO)
            throws DuplicateEntityException {
        return  cartService.createCart(cartDTO);
    }

    @PutMapping
    public CartRequestDTO updateCart(@Validated(OnUpdate.class) @RequestBody CartRequestDTO cartDTO) {
        return  cartService.updateCart(cartDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteCart(@PathVariable int id) {
        cartService.deleteCart(id);
    }
}
