package com.bookstore.servicetests;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.User;
import com.bookstore.models.modelmappers.BookMapper;
import com.bookstore.models.modelmappers.BookMapperImpl;
import com.bookstore.models.modelmappers.UserMapper;
import com.bookstore.models.modelmappers.UserMapperImpl;
import com.bookstore.repositories.UserRepository;
import com.bookstore.services.implementations.UserService;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.ICartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
class UserServiceTests {

    private UserService sut;
    private final CustomFaker faker = new CustomFaker();
    private final BookMapper bookMapper = new BookMapperImpl();
    private final UserMapper userMapper = new UserMapperImpl(bookMapper);

    @MockBean
    private ICartService cartService;
    @MockBean
    private IBookService bookService;
    @MockBean
    private UserRepository userRepository;

    private User user;
    private UserRequestDTO putRequest;
    private UserRequestDTO postRequest;

    @BeforeEach
    void setUp() {

        sut = new UserService(userMapper, cartService, bookService, userRepository);

        user = faker.user().generateUser();
        user.setUserId(1);
        postRequest = faker.user().generatePostRequest();
        putRequest = faker.user().generatePutRequest(user.getUserId());
    }

    @Test
    @DisplayName("Get All Users")
    void getAllUsers() {

        List<User> users = faker.collection(() ->
                faker.user().generateUser())
                .len(3, 5)
                .generate();

        Pageable pageable = mock(Pageable.class);
        Page<User> page = new PageImpl<>(users, pageable, users.size());

        doReturn(page).when(userRepository).findAll(pageable);

        var fetchedPage = sut.getAllUsers(pageable);

        assertTrue(fetchedPage.hasContent());
    }

    @Test
    @DisplayName("Get User DTO By Id")
    void getUserDTOById() {

        doReturn(Optional.of(user)).when(userRepository).findById(anyInt());

        var fetchedUser = sut.getUserDTOById(faker.random().nextInt());

        assertNotNull(fetchedUser);
    }

    @Test
    @DisplayName("Get User DTO By Id - NOT FOUND")
    void getUserDTOByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(userRepository).findById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.getUserDTOById(1), ErrorMessages.USER_NOT_FOUND);
    }

    @Test
    @DisplayName("Get User By Id")
    void getUserById() {

        doReturn(Optional.of(user)).when(userRepository).findById(anyInt());

        var fetchedUser = sut.getUserById(faker.random().nextInt());

        assertNotNull(fetchedUser);
    }

    @Test
    @DisplayName("Get User By Id - NOT FOUND")
    void getUserByIdThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(userRepository).findById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.getUserById(1), ErrorMessages.USER_NOT_FOUND);
    }

    @Test
    @DisplayName("Create User")
    void createUser() throws DuplicateEntityException {

        doReturn(false).when(userRepository).existsByUsername(anyString());
        doReturn(false).when(userRepository).existsByEmail(anyString());
        doReturn(user).when(userRepository).save(any());

        var createdUser = sut.createUser(postRequest);

        assertNotNull(createdUser);
    }

    @Test
    @DisplayName("Create User - DUPLICATE")
    void createUserThrowsDuplicateEntityException() {

        doReturn(true).when(userRepository).existsByUsername(anyString());
        doReturn(true).when(userRepository).existsByEmail(anyString());

        assertThrows(DuplicateEntityException.class, () ->
                sut.createUser(postRequest), ErrorMessages.USER_EMAIL_ASSIGNED);
    }

    @Test
    @DisplayName("Delete User")
    void deleteUser() {

        doReturn(Optional.of(user)).when(userRepository).findById(anyInt());

        sut.deleteUser(user.getUserId());

        verify(userRepository).deleteById(user.getUserId());
    }

    @Test
    @DisplayName("Delete User - NOT FOUND")
    void deleteUserThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(userRepository).findById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.deleteUser(1), ErrorMessages.USER_NOT_FOUND);
    }

    @Test
    @DisplayName("Update User")
    void updateUser() throws DuplicateEntityException {

        doReturn(Optional.of(user)).when(userRepository).findById(putRequest.getUserId());

        var updatedUser = sut.updateUser(putRequest);

        assertEquals(putRequest, updatedUser);
    }

    @Test
    @DisplayName("Update User - NOT FOUND")
    void updateUserThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(userRepository).findById(putRequest.getUserId());

        assertThrows(NoSuchElementException.class, () ->
                sut.updateUser(putRequest), ErrorMessages.USER_NOT_FOUND);
    }

    @Test
    @DisplayName("Update User - DUPLICATE")
    void updateUserThrowsDuplicateEntityException() {

        doReturn(Optional.of(user)).when(userRepository).findById(putRequest.getUserId());
        doReturn(true).when(userRepository).existsByEmail(putRequest.getEmail());
        doReturn(true).when(userRepository).existsByUsername(putRequest.getUsername());

        assertThrows(DuplicateEntityException.class, () ->
                sut.updateUser(putRequest));
    }

    @Test
    @DisplayName("Add Favorite Book")
    void addFavoriteBook() throws DuplicateEntityException {

        Book book = faker.bookProvider().generateBook(faker.genre().generateGenre());

        doReturn(Optional.of(user)).when(userRepository).findByUsername(anyString());
        doReturn(book).when(bookService).getBookById(anyInt());
        doReturn(mock(BookResponseDTO.class)).when(bookService).getBookDTOById(anyInt());

        var addedBook = sut.addFavouriteBook(user.getUsername(), 1);
        assertNotNull(addedBook);
    }

    @Test
    @DisplayName("Add Favorite Book - USER NOT FOUND")
    void addFavoriteBookThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(userRepository).findById(user.getUserId());

        assertThrows(NoSuchElementException.class, () ->
                sut.addFavouriteBook("user", 1));
    }

    @Test
    @DisplayName("Add Favorite Book - BOOK NOT FOUND")
    void addFavoriteBookBookNotFoundThrowsBoSuchElementException() {

        doThrow(NoSuchElementException.class).when(bookService).getBookById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.addFavouriteBook("user", 1));
    }

    @Test
    @DisplayName("Add Favorite Book - DUPLICATE BOOK")
    void addFavoriteBookThrowsDuplicateEntityException() {

        Book book = mock(Book.class);
        Set<Book> books = Set.of(book);
        user.setFavoriteBooks(books);

        doReturn(Optional.of(user)).when(userRepository).findByUsername(anyString());
        doReturn(book).when(bookService).getBookById(anyInt());

        assertThrows(DuplicateEntityException.class, () ->
                sut.addFavouriteBook("user", 1));
    }

    @Test
    @DisplayName("Remove Favorite Book")
    void deleteFavoriteBook() {

        Book book = mock(Book.class);
        Set<Book> books = new HashSet<>();
        books.add(book);

        user.setFavoriteBooks(books);

        doReturn(Optional.of(user)).when(userRepository).findByUsername(anyString());
        doReturn(book).when(bookService).getBookById(anyInt());

        sut.deleteFavoriteBook("user", 1);

        assertFalse(user.getFavoriteBooks().contains(book));
    }

    @Test
    @DisplayName("Remove Favorite Book - USER NOT FOUND")
    void deleteFavoriteBookThrowsNoSuchElementException() {

        doReturn(Optional.empty()).when(userRepository).findByUsername(anyString());

        assertThrows(NoSuchElementException.class, () ->
                sut.deleteFavoriteBook("user" ,1));
    }

    @Test
    @DisplayName("Remove Favorite Book - BOOK NOT FOUND")
    void deleteFavoriteBookBookNotFoundThrowsNoSuchElementException() {

        doReturn(Optional.of(user)).when(userRepository).findByUsername(anyString());
        doThrow(NoSuchElementException.class).when(bookService).getBookById(anyInt());

        assertThrows(NoSuchElementException.class, () ->
                sut.deleteFavoriteBook("user", 1));
    }

    @Test
    @DisplayName("Remove Favorite Book - BOOK NOT IN SET")
    void deleteFavoriteBookBookNotInSetThrowsNoSuchElementException() {

        Book book = mock(Book.class);

        doReturn(book).when(bookService).getBookById(anyInt());
        doReturn(Optional.of(user)).when(userRepository).findByUsername(anyString());

        assertThrows(NoSuchElementException.class, () ->
                sut.deleteFavoriteBook("user", 1));
    }

    @Test
    @DisplayName("Load User By Username")
    void loadUserByUsername() {

        doReturn(Optional.of(user)).when(userRepository).findByUsername(user.getUsername());

        var fetchedUser = sut.loadUserByUsername(user.getUsername());

        assertNotNull(fetchedUser);
    }

    @Test
    @DisplayName("Load User By Username - USER NOT FOUND")
    void loadUserByUserNameThrowsUsernameNotFoundException() {

        doReturn(Optional.empty()).when(userRepository).findByUsername(anyString());

        assertThrows(UsernameNotFoundException.class, () ->
                sut.loadUserByUsername("username"));
    }
}
