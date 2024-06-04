package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.IUserService;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UsersController {

    private final IUserService userService;

    public UsersController(IUserService userService) {
        this.userService = userService;
    }

    @GetMapping()
    public List<UserResponseDTO> getUsers(@RequestParam(name = "page", required = false) Integer page,
                                          @RequestParam(name = "size", required = false) Integer size,
                                          @RequestParam(name = "sort", required = false) String sort,
                                          Pageable pageable) {
        return userService.getAllUsers(pageable);
    }

    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable int id) {
        return userService.getUserDTOById(id);
    }

    @PostMapping
    public UserRequestDTO createUser(@Validated(OnCreate.class) @RequestBody UserRequestDTO userDTO)
            throws DuplicateEntityException {
        return userService.createUser(userDTO);
    }

    @PostMapping("favorite-books/{userId}")
    public BookResponseDTO addFavoriteBook(@PathVariable int userId, @RequestParam int bookId)
            throws DuplicateEntityException {
        return userService.addFavouriteBook(userId, bookId);
    }

    @PutMapping
    public UserRequestDTO updateUser(@Validated(OnUpdate.class) @RequestBody UserRequestDTO userDTO) {
        return userService.updateUser(userDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable int id) {
        userService.deleteUser(id);
    }

    @DeleteMapping("favorite-books/{userId}")
    public void deleteFavoriteBook(@PathVariable int userId, @RequestParam int bookId) {
        userService.deleteFavoriteBook(userId, bookId);
    }
}
