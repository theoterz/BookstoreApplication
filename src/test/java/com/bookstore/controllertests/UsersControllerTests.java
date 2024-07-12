package com.bookstore.controllertests;

import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.controllers.UsersController;
import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.services.interfaces.IUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;
import java.util.NoSuchElementException;

import static com.bookstore.util.JSONHelperClass.toJson;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
class UsersControllerTests {

    private MockMvc mockMvc;
    private final CustomFaker faker = new CustomFaker();

    @MockBean
    private Principal mockPrincipal;
    @MockBean
    private IUserService userService;

    private UserRequestDTO postRequest;
    private UserRequestDTO userRequestDTO;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new UsersController(userService))
                .setControllerAdvice(ControllerExceptionHandler.class)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        postRequest = faker.user().generatePostRequest();
        userRequestDTO = faker.user().generatePutRequest(faker.random().nextInt(1,100));
    }

    @Test
    @DisplayName("Get All Users")
    void getAllUsersTest() throws Exception {

        List<UserResponseDTO> users = faker.collection(() ->
                        faker.user().generateUserResponseDTO())
                .len(3, 5)
                .generate();

        Pageable pageable = PageRequest.of(0, 3);
        Page<UserResponseDTO> page = new PageImpl<>(users, pageable, users.size());

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        ObjectWriter ow = mapper.writer().withDefaultPrettyPrinter();
        String expectedResponse = ow.writeValueAsString(page);

        doReturn(page).when(userService).getAllUsers(any(Pageable.class));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedResponse));
    }

    @Test
    @DisplayName("Get User By Id")
    void getUserByIdTest() throws Exception {

        UserResponseDTO user = faker.user().generateUserResponseDTO();

        doReturn(user).when(userService).getUserDTOById(user.userId());

        mockMvc.perform(get("/users/{userId}", user.userId()))
                .andExpect(status().isOk())
                .andExpect(content().json(toJson(user)));
    }

    @Test
    @DisplayName("Get User By Id - NOT FOUND")
    void getUserByIdThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(userService).getUserDTOById(anyInt());

        mockMvc.perform(get("/users/{userId}", userRequestDTO.getUserId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Register User")
    void createUser() throws Exception {

        doReturn(postRequest).when(userService).createUser(postRequest);

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(postRequest)));
    }

    @Test
    @DisplayName("Register User - DUPLICATE USER")
    void createUserThrowsDuplicateEntityException() throws Exception {

        doThrow(DuplicateEntityException.class).when(userService).createUser(postRequest);

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Register User - VALIDATION ERROR")
    void createUserThrowsMethodArgumentNotValidException() throws Exception {

        UserRequestDTO notValidRequest = UserRequestDTO
                .builder()
                .userId(faker.random().nextInt(1, 100))
                .build();

        mockMvc.perform(post("/users/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(notValidRequest)))
                .andExpect(jsonPath("$.errors.length()").value(4));
    }

    @Test
    @DisplayName("Update User")
    void updateUser() throws Exception {

        doReturn(userRequestDTO).when(userService).updateUser(userRequestDTO);

        mockMvc.perform(put("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(userRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(content().json(toJson(userRequestDTO)));
    }

    @Test
    @DisplayName("Update User - NOT FOUND")
    void updateUserThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(userService).updateUser(userRequestDTO);

        mockMvc.perform(put("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(userRequestDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Update User - VALIDATION ERROR")
    void updateUserThrowsMethodArgumentNotValidException() throws Exception {

        UserRequestDTO notValidRequest = UserRequestDTO.builder().build();

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidRequest)))
                .andExpect(jsonPath("$.errors.length()").value(4));
    }

    @Test
    @DisplayName("Delete User")
    void deleteUser() throws Exception {

        mockMvc.perform(delete("/users/{userId}", userRequestDTO.getUserId()))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(anyInt());
    }

    @Test
    @DisplayName("Delete User - NOT FOUND")
    void deleteUserThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(userService).deleteUser(anyInt());

        mockMvc.perform(delete("/users/{userId}", userRequestDTO.getUserId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Add Favorite Book")
    void addFavoriteBook() throws Exception {

        BookResponseDTO bookResponseDTO = faker.bookProvider().generateResponseDTO();

        doReturn(bookResponseDTO).when(userService).addFavouriteBook(
                userRequestDTO.getUsername(),
                bookResponseDTO.bookId());
        doReturn(userRequestDTO.getUsername()).when(mockPrincipal).getName();

        mockMvc.perform(post("/users/favorite-books")
                    .principal(mockPrincipal)
                    .param("bookId", Integer.toString(bookResponseDTO.bookId())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(bookResponseDTO)));
    }

    @Test
    @DisplayName("Add Favorite Book - DUPLICATE")
    void addFavoriteBookThrowsDuplicateEntityException() throws Exception {

        int bookId = faker.random().nextInt(1, 100);

        doReturn(userRequestDTO.getUsername()).when(mockPrincipal).getName();
        doThrow(DuplicateEntityException.class).when(userService).addFavouriteBook(
                userRequestDTO.getUsername(),
                bookId
        );

        mockMvc.perform(post("/users/favorite-books")
                    .principal(mockPrincipal)
                    .param("bookId", Integer.toString(bookId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Add Favorite Book - NOT FOUND")
    void addFavoriteBookThrowsNoSuchElementException() throws Exception {

        int bookId = faker.random().nextInt(1, 100);

        doReturn(userRequestDTO.getUsername()).when(mockPrincipal).getName();
        doThrow(NoSuchElementException.class).when(userService).addFavouriteBook(
                userRequestDTO.getUsername(),
                bookId
        );

        mockMvc.perform(post("/users/favorite-books")
                        .principal(mockPrincipal)
                        .param("bookId", Integer.toString(bookId)))
                .andExpect(status().isNotFound());

    }

    @Test
    @DisplayName("Remove Favorite Book")
    void removeFavoriteBook() throws Exception {

        int bookId = faker.random().nextInt(1, 100);

        doReturn(userRequestDTO.getUsername()).when(mockPrincipal).getName();

        mockMvc.perform(delete("/users/favorite-books")
                    .principal(mockPrincipal)
                    .param("bookId", Integer.toString(bookId)))
                .andExpect(status().isNoContent());

        verify(userService).deleteFavoriteBook(userRequestDTO.getUsername(), bookId);
    }
}
