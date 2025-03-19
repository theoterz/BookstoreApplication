package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ForeignKeyReferenceException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.annotations.IsAdmin;
import com.bookstore.security.annotations.IsUser;
import com.bookstore.services.interfaces.IGenreService;
import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Tag(name = "Genres")
@RequestMapping("/genres")
@SecurityRequirement(name = "oauth2")
public class GenresController {

  private final IGenreService genreService;

  public GenresController(IGenreService genreService) {
    this.genreService = genreService;
  }

  @GetMapping
  @IsUser
  public ResponseEntity<List<GenreResponseDTO>> getAllGenres() {
    return ResponseEntity.ok().body(genreService.getGenres());
  }

  @IsUser
  @GetMapping("/{genreId}")
  public ResponseEntity<GenreResponseDTO> getGenreById(@PathVariable int genreId) {

    GenreResponseDTO genre = genreService.getGenreDTOById(genreId);

    return ResponseEntity.ok().body(genre);
  }

  @IsAdmin
  @PostMapping
  public ResponseEntity<GenreRequestDTO> createGenre(
      @Validated(OnCreate.class) @RequestBody GenreRequestDTO genreRequestDTO)
      throws DuplicateEntityException {

    GenreRequestDTO createdGenre = genreService.createGenre(genreRequestDTO);

    return ResponseEntity.created(
            ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdGenre.getGenreId())
                .toUri())
        .body(createdGenre);
  }

  @IsAdmin
  @PutMapping
  public ResponseEntity<GenreRequestDTO> updateGenre(
      @Validated(OnUpdate.class) @RequestBody GenreRequestDTO genreRequestDTO) {

    return ResponseEntity.ok().body(genreService.updateGenre(genreRequestDTO));
  }

  @IsAdmin
  @DeleteMapping("/{genreId}")
  public ResponseEntity<GenreResponseDTO> deleteGenre(@PathVariable int genreId)
      throws ForeignKeyReferenceException {

    genreService.deleteGenre(genreId);

    return ResponseEntity.noContent().build();
  }
}
