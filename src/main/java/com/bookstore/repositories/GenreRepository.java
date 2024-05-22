package com.bookstore.repositories;

import com.bookstore.models.entities.Genre;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

@Transactional
public interface GenreRepository extends JpaRepository<Genre, Integer> {
}
