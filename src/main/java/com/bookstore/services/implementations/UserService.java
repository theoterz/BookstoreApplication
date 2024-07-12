package com.bookstore.services.implementations;

import com.bookstore.enums.Role;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.UserMapper;
import com.bookstore.repositories.UserRepository;
import com.bookstore.security.UserPrincipals;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.ICartService;
import com.bookstore.services.interfaces.IUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class UserService implements IUserService, UserDetailsService {

    private final UserMapper userMapper;
    private final ICartService cartService;
    private final IBookService bookService;
    private final UserRepository userRepository;

    public UserService(UserMapper userMapper, ICartService cartService, IBookService bookService, UserRepository userRepository) {
        this.userMapper = userMapper;
        this.cartService = cartService;
        this.bookService = bookService;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::userToUserResponseDTO);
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

        if(userRepository.existsByEmail(userDTO.getEmail()) ||
                userRepository.existsByUsername(userDTO.getUsername()))
                    throw new DuplicateEntityException(ErrorMessages.USER_EMAIL_ASSIGNED);

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        User user = userMapper.userRequestDTOToUser(userDTO);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        User newUser = userRepository.save(user);

        cartService.createCart(newUser);

        return userMapper.userToUserRequestDTO(newUser);
    }

    @Override
    @Transactional
    public void deleteUser(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.USER_NOT_FOUND));

        new HashSet<>(user.getFavoriteBooks()).forEach(user::removeFavoriteBook);

        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public UserRequestDTO updateUser(UserRequestDTO userDTO) throws DuplicateEntityException {

        User user = userMapper.userRequestDTOToUser(userDTO);

        var fetchedUser = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.USER_NOT_FOUND));

        if(userRepository.existsByEmail(userDTO.getEmail()) ||
                userRepository.existsByUsername(userDTO.getUsername()))
            throw new DuplicateEntityException(ErrorMessages.USER_EMAIL_ASSIGNED);

        fetchedUser.setUsername(user.getUsername());
        fetchedUser.setPassword(user.getPassword());
        fetchedUser.setEmail(user.getEmail());

        return userMapper.userToUserRequestDTO(fetchedUser);
    }

    @Override
    @Transactional
    public BookResponseDTO addFavouriteBook(String username, Integer bookId) throws DuplicateEntityException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.USER_NOT_FOUND));

        Book book = bookService.getBookById(bookId);
        Set<Book> favoriteBooks = user.getFavoriteBooks();

        if (favoriteBooks.contains(book))
            throw  new DuplicateEntityException(ErrorMessages.USER_FAVORITE_BOOK_EXISTS);

        user.addFavoriteBook(book);

        return bookService.getBookDTOById(bookId);
    }

    @Override
    @Transactional
    public void deleteFavoriteBook(String username, Integer bookId) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.USER_NOT_FOUND));

        Book favoriteBook = bookService.getBookById(bookId);

        if (user.getFavoriteBooks().contains(favoriteBook))
        {
            user.removeFavoriteBook(favoriteBook);
        }
        else
            throw new NoSuchElementException(ErrorMessages.BOOK_NOT_FOUND);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<User> user = userRepository.findByUsername(username);

        if(user.isPresent())
            return new UserPrincipals(user.get());
        else
            throw new UsernameNotFoundException(ErrorMessages.USER_NOT_FOUND);
    }
}
