package com.bookstore.services.implementations;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.UserMapper;
import com.bookstore.repositories.UserRepository;
import com.bookstore.services.interfaces.IUserService;
import org.springframework.data.domain.Pageable;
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
    public List<UserResponseDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).stream().map(userMapper::userToUserResponseDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserDTOById(Integer id) {
        return userMapper.userToUserResponseDTO(userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.USER_NOT_FOUND)));
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.USER_NOT_FOUND));
    }

    @Override
    @Transactional
    public UserRequestDTO createUser(UserRequestDTO userDTO) throws DuplicateEntityException {

        if(userRepository.existsByEmail(userDTO.getEmail()))
            throw new DuplicateEntityException(ErrorMessages.USER_EMAIL_ASSIGNED);

        User user = userMapper.userRequestDTOToUser(userDTO);
        return userMapper.userToUserRequestDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public UserRequestDTO updateUser(UserRequestDTO userDTO) {

        User user = userMapper.userRequestDTOToUser(userDTO);

        var fetchedUser = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.USER_NOT_FOUND));

        fetchedUser.setUsername(user.getUsername());
        fetchedUser.setEmail(user.getEmail());

        return userMapper.userToUserRequestDTO(fetchedUser);
    }
}
