package com.bookstore.services.interfaces;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Genre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IGenreService {
    Page<GenreResponseDTO> getGenres(Pageable pageable);
    Genre getGenreByName(String genreName);
    Genre getGenreById(int genreId);
    GenreResponseDTO getGenreDTOById(int genreId);
    GenreRequestDTO createGenre(GenreRequestDTO genreRequestDTO) throws DuplicateEntityException;
    GenreRequestDTO updateGenre(GenreRequestDTO genreRequestDTO);
    void deleteGenre(int genreId);
}
