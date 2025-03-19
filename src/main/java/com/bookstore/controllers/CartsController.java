package com.bookstore.controllers;

import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.security.annotations.IsAdmin;
import com.bookstore.security.annotations.IsUser;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Carts")
@RequestMapping("/carts")
@SecurityRequirement(name = "oauth2")
public class CartsController {

  private final ICartService cartService;
  private final ICartItemService cartItemService;

  public CartsController(ICartService cartService, ICartItemService cartItemService) {
    this.cartService = cartService;
    this.cartItemService = cartItemService;
  }

  @IsAdmin
  @GetMapping
  public ResponseEntity<List<CartResponseDTO>> getAllCarts() {

    List<CartResponseDTO> carts = cartService.getAllCarts();
    List<CartItemResponseDTO> cartItems = cartItemService.getAllCartItemDTOs();

    for (CartResponseDTO cart : carts) {
      cartItemService.mapCartItemsToCarts(cart, cartItems);
    }

    return ResponseEntity.ok().body(carts);
  }

  @IsUser
  @GetMapping("/user/{userId}")
  public ResponseEntity<CartResponseDTO> getCartByUserId(@PathVariable int userId) {

    CartResponseDTO cart = cartService.getCartByUserId(userId);
    List<CartItemResponseDTO> cartItems = cartItemService.getCartItemDTOsByUserId(userId);

    cart.setCartItems(cartItems);

    return ResponseEntity.ok().body(cart);
  }

  @IsAdmin
  @GetMapping("/{id}")
  public ResponseEntity<CartResponseDTO> getCartById(@PathVariable int id) {

    CartResponseDTO cart = cartService.getCartDTOById(id);
    cart.setCartItems(cartItemService.getCartItemDTOsByCartId(id));

    return ResponseEntity.ok().body(cart);
  }
}
