package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ForeignKeyReferenceException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.Authorized;
import com.bookstore.services.interfaces.IGenreService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;


@RestController
@RequestMapping("/genres")
public class GenresController {

    private final IGenreService genreService;

    public GenresController(IGenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<List<GenreResponseDTO>> getAllGenres() {
        return ResponseEntity
                .ok()
                .body(genreService.getGenres());
    }

    @GetMapping("/{genreId}")
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<GenreResponseDTO> getGenreById(@PathVariable int genreId) {

        GenreResponseDTO genre = genreService.getGenreDTOById(genreId);

        return ResponseEntity
                .ok()
                .body(genre);
    }

    @PostMapping
    @PreAuthorize(Authorized.ADMIN)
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
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<GenreRequestDTO> updateGenre(@Validated(OnUpdate.class) @RequestBody GenreRequestDTO genreRequestDTO) {

        return ResponseEntity
                .ok()
                .body(genreService.updateGenre(genreRequestDTO));
    }

    @DeleteMapping("/{genreId}")
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<GenreResponseDTO> deleteGenre(@PathVariable int genreId)
            throws ForeignKeyReferenceException {

        genreService.deleteGenre(genreId);

        return ResponseEntity.noContent().build();
    }
}
