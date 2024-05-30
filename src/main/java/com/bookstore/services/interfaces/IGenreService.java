package com.bookstore.services.interfaces;

import com.bookstore.models.entities.Genre;

public interface IGenreService {
    Genre getGenreByName(String genreName);
    Genre getGenreById(int genreId);
}
