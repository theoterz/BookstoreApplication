package com.bookstore.repositories;

import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Genre;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface GenreRepository extends JpaRepository<Genre, Integer> {
  Optional<Genre> findByName(String name);

  boolean existsByName(String name);

  @Query(
      value =
          """
            SELECT
             new com.bookstore.models.dtos.responsedtos.GenreResponseDTO
             (g.genreId, g.name)
             FROM Genre g
            """)
  List<GenreResponseDTO> findAllGenreDTOs();

  @Query(
      value =
          """
            SELECT
             new com.bookstore.models.dtos.responsedtos.GenreResponseDTO
             (g.genreId, g.name)
             FROM Genre g
             WHERE g.genreId = ?1
            """)
  Optional<GenreResponseDTO> findDTOById(int genreId);

  @Query(
      value =
          """
            SELECT CASE WHEN EXISTS
            (SELECT genre_id
            FROM books WHERE genre_id = ?1)
            THEN TRUE
            ELSE FALSE
            END;
            """,
      nativeQuery = true)
  boolean genreReferencedByBook(Integer genreId);
}
