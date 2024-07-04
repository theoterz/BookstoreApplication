package com.bookstore.servicetests;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.exceptions.ForeignKeyReferenceException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Genre;
import com.bookstore.models.modelmappers.GenreMapper;
import com.bookstore.repositories.GenreRepository;
import com.bookstore.services.implementations.GenreService;
import com.bookstore.services.interfaces.IGenreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class GenreServiceTest {

    @MockBean
    private GenreRepository genreRepository;

    @Autowired
    private GenreMapper genreMapper;

    private Genre genre;
    private IGenreService sut;
    private GenreResponseDTO genreDTO;
    private GenreRequestDTO genreRequestDTO;

    @BeforeEach
    void setUp() {

        sut = new GenreService(genreMapper, genreRepository);

        genre = Genre.builder().genreId(1).name("Fantasy").build();
        genreDTO = new GenreResponseDTO(1, "Fantasy");
        genreRequestDTO = genreMapper.genreToGenreRequestDTO(genre);
    }

    @Test
    @DisplayName("Get All Genres")
    void getAllGenres() {

        var list = List.of(genreDTO);
        doReturn(list).when(genreRepository).findAllGenreDTOs();

        var fetchedList = sut.getGenres();

        assertFalse(fetchedList.isEmpty());
    }

    @Test
    @DisplayName("Get Genre By Name")
    void getGenreByName() {

        doReturn(Optional.of(genre)).when(genreRepository).findByName(anyString());

        var fetchedGenre = sut.getGenreByName(genre.getName());

        assertNotNull(fetchedGenre);
        verify(genreRepository).findByName(genre.getName());
    }

    @Test
    @DisplayName("Get Genre By Name - NOT FOUND")
    void getGenreByNameThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(genreRepository).findByName(anyString());

        assertThrows(NoSuchElementException.class, () ->
                sut.getGenreByName("Fantasy"), ErrorMessages.GENRE_NOT_FOUND);
    }

    @Test
    @DisplayName("Get Genre By Id")
    void getGenreById() {

        doReturn(Optional.of(genre)).when(genreRepository).findById(anyInt());

        var fetchedGenre = sut.getGenreById(genre.getGenreId());

        assertNotNull(fetchedGenre);
        verify(genreRepository).findById(genre.getGenreId());
    }

    @Test
    @DisplayName("Get Genre By Id - NOT FOUND")
    void getGenreByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(genreRepository).findById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.getGenreById(1), ErrorMessages.GENRE_NOT_FOUND);
    }

    @Test
    @DisplayName("Get Genre DTO By Id")
    void getGenreDTOById() {

        doReturn(Optional.of(genreDTO)).when(genreRepository).findDTOById(anyInt());

        var fetchedGenre = sut.getGenreDTOById(1);

        assertNotNull(fetchedGenre);
        verify(genreRepository).findDTOById(genreDTO.genreId());
    }

    @Test
    @DisplayName("Get Genre DTO By Id - NOT FOUND")
    void getGenreDTOByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(genreRepository).findDTOById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.getGenreDTOById(1), ErrorMessages.GENRE_NOT_FOUND);
    }

    @Test
    @DisplayName("Create Genre")
    void createGenre() throws DuplicateEntityException {

        doReturn(false).when(genreRepository).existsByName(anyString());
        doReturn(genre).when(genreRepository).save(any());

        var createdGenre = sut.createGenre(genreRequestDTO);

        assertEquals(createdGenre, genreRequestDTO);
        verify(genreRepository).existsByName(genreRequestDTO.getName());
        verify(genreRepository).save(genre);
    }

    @Test
    @DisplayName("Create Genre - DUPLICATE")
    void createGenreThrowsDuplicateEntityException() {

        doReturn(true).when(genreRepository).existsByName(any());

        assertThrows(DuplicateEntityException.class, () ->
                sut.createGenre(genreRequestDTO));
    }

    @Test
    @DisplayName("Update Genre")
    void updateGenre() {

        doReturn(Optional.of(genre)).when(genreRepository).findById(anyInt());

        var updatedGenre = sut.updateGenre(genreRequestDTO);

        assertEquals(updatedGenre, genreRequestDTO);
        verify(genreRepository).findById(genreRequestDTO.getGenreId());
    }

    @Test
    @DisplayName("Genre Update - NOT FOUND")
    void updateGenreThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(genreRepository).findById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.updateGenre(genreRequestDTO));
    }

    @Test
    @DisplayName("Delete Genre")
    void deleteGenre() throws ForeignKeyReferenceException {
        doReturn(false).when(genreRepository).genreReferencedByBook(anyInt());

        sut.deleteGenre(genre.getGenreId());

        verify(genreRepository).genreReferencedByBook(genre.getGenreId());
        verify(genreRepository).deleteById(genre.getGenreId());
    }

    @Test
    @DisplayName("Delete Genre - REFERENCED BY BOOK")
    void deleteGenreThrowsForeignKeyReferenceException() {
        doReturn(true).when(genreRepository).genreReferencedByBook(anyInt());

        assertThrows(ForeignKeyReferenceException.class, () ->
                sut.deleteGenre(genre.getGenreId()));
    }
}
