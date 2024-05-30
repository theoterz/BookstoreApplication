package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.UserDTO;
import com.bookstore.models.dtos.UserViewDTO;
import com.bookstore.models.entities.User;

import java.util.List;

public interface IUserService {

    List<UserViewDTO> getAllUsers();
    UserViewDTO getUserDTOById(Integer id);
    User getUserById(Integer id);
    UserDTO createUser(UserDTO user);
    void deleteUser(Integer id);
    UserDTO updateUser(UserDTO user);
}
