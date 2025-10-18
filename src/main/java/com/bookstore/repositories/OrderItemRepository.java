package com.bookstore.repositories;

import com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO;
import com.bookstore.models.entities.OrderItem;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

  @Query(
      value =
          """
            SELECT
             new com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO
             (o.orderItemId, o.order.orderId, o.book.title, o.quantity, o.totalPrice)
             FROM OrderItem o
            """)
  List<OrderItemResponseDTO> findAllDTOs();

  @Query(
      value =
          """
            SELECT
             new com.bookstore.models.dtos.responsedtos.OrderItemResponseDTO
             (o.orderItemId, o.order.orderId, o.book.title, o.quantity, o.totalPrice)
             FROM OrderItem o
             WHERE o.order.orderId = ?1
            """)
  List<OrderItemResponseDTO> findDTOsByOrderId(int orderId);
}
