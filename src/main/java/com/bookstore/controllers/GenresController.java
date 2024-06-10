package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.IGenreService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;


@RestController
@RequestMapping("/genres")
public class GenresController {

    private final IGenreService genreService;

    public GenresController(IGenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    public ResponseEntity<Page<GenreResponseDTO>> getAllGenres(Pageable pageable) {
        return ResponseEntity
                .ok()
                .body(genreService.getGenres(pageable));
    }

    @GetMapping("/{genreId}")
    public ResponseEntity<GenreResponseDTO> getGenreById(@PathVariable int genreId) {

        GenreResponseDTO genre = genreService.getGenreDTOById(genreId);

        return ResponseEntity
                .ok()
                .body(genre);
    }

    @PostMapping
    public ResponseEntity<GenreRequestDTO> createGenre(@Validated(OnCreate.class) @RequestBody GenreRequestDTO genreRequestDTO)
            throws DuplicateEntityException {

        GenreRequestDTO createdGenre = genreService.createGenre(genreRequestDTO);

        return ResponseEntity
                .created(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(createdGenre.getGenreId()).toUri())
                .body(createdGenre);
    }

    @PutMapping
    public ResponseEntity<GenreRequestDTO> updateGenre(@Validated(OnUpdate.class) @RequestBody GenreRequestDTO genreRequestDTO) {

        return ResponseEntity
                .ok()
                .body(genreService.updateGenre(genreRequestDTO));
    }

    @DeleteMapping("/{genreId}")
    public ResponseEntity<GenreResponseDTO> deleteGenre(@PathVariable int genreId) {

        genreService.deleteGenre(genreId);

        return ResponseEntity.noContent().build();
    }
}
