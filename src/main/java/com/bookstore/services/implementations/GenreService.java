package com.bookstore.services.implementations;

import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.entities.Genre;
import com.bookstore.repositories.GenreRepository;
import com.bookstore.services.interfaces.IGenreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class GenreService implements IGenreService {

    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Genre getGenreByName(String genreName) {
        return genreRepository.findByName(genreName)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.GENRE_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public Genre getGenreById(int genreId) {
        return genreRepository.findById(genreId)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.GENRE_NOT_FOUND));
    }
}
