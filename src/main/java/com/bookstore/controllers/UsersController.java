package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.annotations.IsAdmin;
import com.bookstore.security.annotations.IsUser;
import com.bookstore.services.interfaces.IUserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Tag(name = "Users")
@RequestMapping("/users")
@SecurityRequirement(name = "oauth2")
public class UsersController {

  private final IUserService userService;

  public UsersController(IUserService userService) {
    this.userService = userService;
  }

  @IsAdmin
  @GetMapping()
  public ResponseEntity<Page<UserResponseDTO>> getUsers(Pageable pageable) {
    return ResponseEntity.ok().body(userService.getAllUsers(pageable));
  }

  @IsAdmin
  @GetMapping("/{id}")
  public ResponseEntity<UserResponseDTO> getUserById(@PathVariable int id) {
    return ResponseEntity.ok().body(userService.getUserDTOById(id));
  }

  @IsAdmin
  @PostMapping
  public ResponseEntity<UserRequestDTO> createUser(
      @Validated(OnCreate.class) @RequestBody UserRequestDTO userDTO)
      throws DuplicateEntityException {

    UserRequestDTO newUser = userService.createUser(userDTO);

    return ResponseEntity.created(
            ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(newUser.getUserId())
                .toUri())
        .body(newUser);
  }

  @IsAdmin
  @PostMapping("favorite-books/{userId}")
  public ResponseEntity<BookResponseDTO> addFavoriteBook(
      @PathVariable int userId, @RequestParam int bookId) throws DuplicateEntityException {
    return ResponseEntity.ok().body(userService.addFavouriteBook(userId, bookId));
  }

  @IsUser
  @PutMapping
  public ResponseEntity<UserRequestDTO> updateUser(
      @Validated(OnUpdate.class) @RequestBody UserRequestDTO userDTO) {
    return ResponseEntity.ok().body(userService.updateUser(userDTO));
  }

  @IsAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<UserResponseDTO> deleteUser(@PathVariable int id) {

    userService.deleteUser(id);

    return ResponseEntity.noContent().build();
  }

  @IsUser
  @DeleteMapping("favorite-books/{userId}")
  public ResponseEntity<UserResponseDTO> deleteFavoriteBook(
      @PathVariable int userId, @RequestParam int bookId) {

    userService.deleteFavoriteBook(userId, bookId);

    return ResponseEntity.noContent().build();
  }
}
