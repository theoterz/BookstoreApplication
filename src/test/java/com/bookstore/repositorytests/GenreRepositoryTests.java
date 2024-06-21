package com.bookstore.repositorytests;

import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Genre;
import com.bookstore.repositories.GenreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Sql("/test-data.sql")
class GenreRepositoryTests {

    @Autowired
    private GenreRepository genreRepository;

    private Genre genre;

    @BeforeEach
    void setUp() {
        genre = Genre.builder().genreId(1).name("Fantasy").build();
    }

    @Test
    @DisplayName("Find Genre By Name - FOUND")
    void findGenreByName() {

        var fetchedGenre = genreRepository.findByName(genre.getName());

        assertTrue(fetchedGenre.isPresent());
        assertEquals(fetchedGenre.get(), genre);
    }

    @Test
    @DisplayName("Find Genre By Name - NOT FOUND")
    void findGenreByNameNotFound() {

        var fetchedGenre = genreRepository.findByName("Horror");

        assertTrue(fetchedGenre.isEmpty());
    }

    @Test
    @DisplayName("Genre Exists By Name - TRUE")
    void genreExistsByName() {
        assertTrue(genreRepository.existsByName(genre.getName()));
    }

    @Test
    @DisplayName("Genre Exists By Name - FALSE")
    void genreExistsByNameFalse() {
        assertFalse(genreRepository.existsByName("Horror"));
    }

    @Test
    @DisplayName("Find All Genre DTOs")
    void findAllGenreDTOs() {

        var fetchedList = genreRepository.findAllGenreDTOs();

        assertEquals(4, fetchedList.size());
        fetchedList.forEach(item ->
                assertInstanceOf(GenreResponseDTO.class, item));
    }

    @Test
    @DisplayName("Find Genre DTO By Id - FOUND")
    void findGenreDTOById() {

        GenreResponseDTO genreDTO = new GenreResponseDTO(1, "Fantasy");

        var fetchedGenre = genreRepository.findDTOById(genre.getGenreId());

        assertTrue(fetchedGenre.isPresent());
        assertEquals(fetchedGenre.get(), genreDTO);
    }

    @Test
    @DisplayName("Find Genre By Id - NOT FOUND")
    void findGenreDTOByIdNotFound() {

        var fetchedGenre = genreRepository.findDTOById(10);

        assertTrue(fetchedGenre.isEmpty());
    }

    @Test
    @DisplayName("Genre Referenced By Book - TRUE")
    void genreReferencedByBookTrue() {
        assertTrue(genreRepository.genreReferencedByBook(genre.getGenreId()));
    }

    @Test
    @DisplayName("Genre Referenced By Book - FALSE")
    void genreReferencedByBookFalse() {
        assertFalse(genreRepository.genreReferencedByBook(3));
    }
}
