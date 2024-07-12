package com.bookstore.services.interfaces;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IUserService {

    Page<UserResponseDTO> getAllUsers(Pageable pageable);
    UserResponseDTO getUserDTOById(Integer id);
    User getUserById(Integer id);
    UserRequestDTO createUser(UserRequestDTO user) throws DuplicateEntityException;
    void deleteUser(Integer id);
    UserRequestDTO updateUser(UserRequestDTO user) throws DuplicateEntityException;
    BookResponseDTO addFavouriteBook(String username, Integer bookId) throws DuplicateEntityException;
    void deleteFavoriteBook(String username, Integer bookId);
}
