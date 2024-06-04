package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.IGenreService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/genres")
public class GenresController {

    private final IGenreService genreService;

    public GenresController(IGenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    public Page<GenreResponseDTO> getAllGenres(Pageable pageable) {
        return genreService.getGenres(pageable);
    }

    @GetMapping("/{genreId}")
    public GenreResponseDTO getGenreById(@PathVariable int genreId) {
        return genreService.getGenreDTOById(genreId);
    }

    @PostMapping
    public GenreRequestDTO createGenre(@Validated(OnCreate.class) @RequestBody GenreRequestDTO genreRequestDTO)
            throws DuplicateEntityException {
        return genreService.createGenre(genreRequestDTO);
    }

    @PutMapping
    public GenreRequestDTO updateGenre(@Validated(OnUpdate.class) @RequestBody GenreRequestDTO genreRequestDTO) {
        return genreService.updateGenre(genreRequestDTO);
    }

    @DeleteMapping("/{genreId}")
    public void deleteGenre(@PathVariable int genreId) {
        genreService.deleteGenre(genreId);
    }
}
