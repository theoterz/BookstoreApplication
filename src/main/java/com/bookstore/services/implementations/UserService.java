package com.bookstore.services.implementations;

import com.bookstore.models.dtos.UserDTO;
import com.bookstore.models.dtos.UserViewDTO;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.UserMapper;
import com.bookstore.repositories.UserRepository;
import com.bookstore.services.interfaces.IUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserService implements IUserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;

    public UserService(UserMapper userMapper, UserRepository userRepository) {
        this.userMapper = userMapper;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserViewDTO> getAllUsers() {
        return userRepository.findAll().stream().map(userMapper::userToUserViewDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserViewDTO getUserDTOById(Integer id) {
        return userMapper.userToUserViewDTO(userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User with id " + id + " not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User with id " + id + " not found"));
    }

    @Override
    @Transactional
    public UserDTO createUser(UserDTO userDTO) {
        User user = userMapper.userDTOToUser(userDTO);
        return userMapper.userToUserDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public UserDTO updateUser(UserDTO userDTO) {

        User user = userMapper.userDTOToUser(userDTO);

        var fetchedUser = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User with id " + user.getUserId() + " not found"));

        fetchedUser.setUsername(user.getUsername());
        fetchedUser.setEmail(user.getEmail());

        return userMapper.userToUserDTO(fetchedUser);
    }
}
