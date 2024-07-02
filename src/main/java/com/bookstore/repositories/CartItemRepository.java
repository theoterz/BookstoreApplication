package com.bookstore.repositories;

import com.bookstore.models.dtos.responsedtos.CartItemResponseDTO;
import com.bookstore.models.entities.CartItem;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    List<CartItem> findByCartCartId(Integer cartId);
    boolean existsByCartCartIdAndBookBookId(Integer bookId, Integer cartId);

    @Query(value = """
            SELECT
             new com.bookstore.models.dtos.responsedtos.CartItemResponseDTO
             (ci.cartItemId, ci.cart.cartId, ci.book.title, ci.quantity, ci.totalPrice)
             FROM CartItem ci
            """)
    List<CartItemResponseDTO> findAllDTOs();

    @Query(value = """
            SELECT
             new com.bookstore.models.dtos.responsedtos.CartItemResponseDTO
             (ci.cartItemId, ci.cart.cartId, ci.book.title, ci.quantity, ci.totalPrice)
             FROM CartItem ci
             WHERE ci.cart.cartId = ?1
            """)
    List<CartItemResponseDTO> findCartItemDTOsByCartId(int cartId);

    @Query(value = """
            SELECT
             new com.bookstore.models.dtos.responsedtos.CartItemResponseDTO
             (ci.cartItemId, ci.cart.cartId, ci.book.title, ci.quantity, ci.totalPrice)
             FROM CartItem ci
             WHERE ci.cart.user.userId = ?1
            """)
    List<CartItemResponseDTO> findCartItemByUserId(int userId);
}
