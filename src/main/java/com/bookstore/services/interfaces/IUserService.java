package com.bookstore.services.interfaces;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.entities.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IUserService {

    List<UserResponseDTO> getAllUsers(Pageable pageable);
    UserResponseDTO getUserDTOById(Integer id);
    User getUserById(Integer id);
    UserRequestDTO createUser(UserRequestDTO user) throws DuplicateEntityException;
    void deleteUser(Integer id);
    UserRequestDTO updateUser(UserRequestDTO user);
}
