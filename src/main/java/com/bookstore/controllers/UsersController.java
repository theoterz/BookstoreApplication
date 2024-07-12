package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.Authorized;
import com.bookstore.services.interfaces.IUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.Principal;

@RestController
@RequestMapping("/users")
public class UsersController {

    private final IUserService userService;

    public UsersController(IUserService userService) {
        this.userService = userService;
    }

    @GetMapping()
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<Page<UserResponseDTO>> getUsers(Pageable pageable) {
        return ResponseEntity
                .ok()
                .body(userService.getAllUsers(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable int id) {
        return ResponseEntity
                .ok()
                .body(userService.getUserDTOById(id));
    }

    @PostMapping("/register")
    public ResponseEntity<UserRequestDTO> createUser(@Validated(OnCreate.class) @RequestBody UserRequestDTO userDTO)
            throws DuplicateEntityException {

        UserRequestDTO newUser = userService.createUser(userDTO);

        return ResponseEntity
                .created(UriComponentsBuilder
                        .fromUriString("/users")
                        .path("/{id}")
                        .buildAndExpand(newUser.getUserId()).toUri())
                .body(newUser);
    }

    @PostMapping("/favorite-books")
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<BookResponseDTO> addFavoriteBook(@RequestParam int bookId, Principal principal)
            throws DuplicateEntityException {
        return ResponseEntity
                .ok()
                .body(userService.addFavouriteBook(principal.getName(), bookId));
    }

    @PutMapping
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<UserRequestDTO> updateUser(@Validated(OnUpdate.class) @RequestBody UserRequestDTO userDTO)
            throws DuplicateEntityException {
        return ResponseEntity
                .ok()
                .body(userService.updateUser(userDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Authorized.ADMIN)
    public ResponseEntity<UserResponseDTO> deleteUser(@PathVariable int id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/favorite-books")
    @PreAuthorize(Authorized.USER)
    public ResponseEntity<UserResponseDTO> deleteFavoriteBook(@RequestParam int bookId, Principal principal) {

        userService.deleteFavoriteBook(principal.getName(), bookId);

        return ResponseEntity.noContent().build();
    }
}
