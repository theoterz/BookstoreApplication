package com.bookstore.services.implementations;


import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.CartItemRequestDTO;
import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.dtos.responsedtos.CartResponseDTO;
import com.bookstore.models.entities.Cart;
import com.bookstore.models.entities.CartItem;
import com.bookstore.models.modelmappers.CartItemMapper;
import com.bookstore.repositories.CartItemRepository;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.ICartItemService;
import com.bookstore.services.interfaces.ICartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CartItemService implements ICartItemService {

    private final ICartService cartService;
    private final IBookService bookService;
    private final CartItemMapper cartItemMapper;
    private final CartItemRepository cartItemRepository;

    public CartItemService(ICartService cartService, CartItemMapper cartItemMapper, IBookService bookService, CartItemRepository cartItemRepository) {
        this.cartService = cartService;
        this.bookService = bookService;
        this.cartItemMapper = cartItemMapper;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItemResponseDTO> getAllCartItemDTOs() {
        return cartItemRepository.findAllDTOs();
    }

    @Override
    public List<CartItem> getCartItemsByCartId(int cartId) {
        return cartItemRepository.findByCartCartId(cartId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItemResponseDTO> getCartItemDTOsByCartId(int cartId) {
        return cartItemRepository.findCartItemDTOsByCartId(cartId);
    }

    @Override
    @Transactional
    public CartItemRequestDTO createCartItem(CartItemRequestDTO cartItemDTO, String username)
            throws DuplicateEntityException{

        Cart cart = (cartService.getCartByUser(username));

        if (cartItemRepository.existsByCartCartIdAndBookBookId(cart.getCartId(), cartItemDTO.getBookId()))
            throw new DuplicateEntityException(ErrorMessages.BOOK_ALREADY_IN_CART);

        CartItem cartItem = cartItemMapper.cartItemRequestDTOToCartItem(cartItemDTO);

        cartItem.setCart(cart);

        cartItem.setBook(bookService.getBookById(cartItemDTO.getBookId()));

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        cartItemRepository.save(cartItem);
        return cartItemMapper.cartItemToCartItemRequestDTO(cartItem);
    }

    @Override
    @Transactional
    public CartItemRequestDTO updateCartItem(CartItemRequestDTO cartItemDTO) {

        CartItem cartItem = cartItemRepository.findById(cartItemDTO.getCartItemId())
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.CART_ITEM_NOT_FOUND));

        cartItem.setQuantity(cartItemDTO.getQuantity());

        cartItem.setTotalPrice(cartItem.getQuantity() * cartItem.getBook().getPrice());

        return cartItemMapper.cartItemToCartItemRequestDTO(cartItem);
    }

    @Override
    @Transactional
    public void deleteCartItem(int cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    public void mapCartItemsToCarts(CartResponseDTO cartViewDTO, List<CartItemResponseDTO> cartItems) {
        cartViewDTO.setCartItems(
                cartItems
                        .stream()
                        .filter(cartItem -> cartItem.cartId() == cartViewDTO.getCartId())
                        .toList()
        );
    }
}
