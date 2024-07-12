package com.bookstore.integration;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.enums.Role;
import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.models.entities.User;
import com.bookstore.repositories.BookRepository;
import com.bookstore.repositories.CartRepository;
import com.bookstore.repositories.GenreRepository;
import com.bookstore.repositories.UserRepository;
import com.bookstore.services.implementations.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.security.Principal;
import java.util.List;

import static com.bookstore.util.JSONHelperClass.getJSONObject;
import static com.bookstore.util.JSONHelperClass.toJson;
import static com.bookstore.util.PrincipalHelperClass.createPrincipal;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserIntegrationTests extends BaseIntegrationTest {

    private MockMvc mockMvc;
    private final CustomFaker faker = new CustomFaker();

    @Autowired
    private UserService userService;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private GenreRepository genreRepository;

    private User user;
    private UserRequestDTO putRequest;
    private UserRequestDTO postRequest;

    @BeforeEach
    void setUp(WebApplicationContext wac) {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();

        user = userRepository.save(faker.user().generateUser());
        postRequest = faker.user().generatePostRequest();
        putRequest = faker.user().generatePutRequest(user.getUserId());
    }

    @Test
    void getAllUsers() throws Exception {

        makeUserAdmin();

        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        List<User> users = faker.collection(() ->
                faker.user().generateUser())
                .len(4,5)
                .generate();

        userRepository.saveAll(users);

        mockMvc.perform(get("/users")
                    .param("page", "0")
                    .param("size", "3")
                    .param("sort", "username,asc")
                    .principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.first").value(true));
    }

    @Test
    void createUser() throws Exception {

        //Register new user
        MvcResult response = mockMvc.perform(post("/users/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(postRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        //Get new user's location
        String location = response.getResponse().getHeader("Location");
        assertNotNull(location);

        //Change the user's role to admin in order to make a get request
        UserRequestDTO createdUser = (UserRequestDTO) getJSONObject(
                response.getResponse().getContentAsString(), UserRequestDTO.class
        );

        var fetchedUser = userRepository.findById(createdUser.getUserId());
        assertTrue(fetchedUser.isPresent());

        makeUserAdmin();

        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        //Get created user
        response = mockMvc.perform(get(location)
                        .principal(principal))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        UserResponseDTO responseDTO = (UserResponseDTO) getJSONObject(
                response.getResponse().getContentAsString(), UserResponseDTO.class);

        assertNotNull(responseDTO);
        assertTrue(userRepository.existsById(responseDTO.userId()));

        //Attempt adding the same user twice
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUser() throws Exception {

        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        mockMvc.perform(put("/users")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(putRequest.getUserId()))
                .andExpect(jsonPath("$.username").value(putRequest.getUsername()))
                .andExpect(jsonPath("$.password").value(putRequest.getPassword()))
                .andExpect(jsonPath("$.email").value(putRequest.getEmail()));
    }
    
    @Test
    void deleteUser() throws Exception {

        Genre genre = genreRepository.save(faker.genre().generateGenre());
        Book book = bookRepository.save(faker.bookProvider().generateBook(genre));
        var cart = cartRepository.save(faker.cart().generateCart(user));

        user.addFavoriteBook(book);
        makeUserAdmin();

        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        mockMvc.perform(delete("/users/{userId}", user.getUserId())
                    .principal(principal))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.existsById(user.getUserId()));
        //Test if the cart is deleted
        assertFalse(cartRepository.existsById(cart.getCartId()));
    }

    @Test
    void favoriteBookTests() throws Exception {

        Genre genre = genreRepository.save(faker.genre().generateGenre());
        Book book = bookRepository.save(faker.bookProvider().generateBook(genre));

        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        mockMvc.perform(post("/users/favorite-books")
                        .principal(principal)
                        .param("bookId", Integer.toString(book.getBookId())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookId").value(book.getBookId()));

        //Attempt adding a book to the favorites set twice
        mockMvc.perform(post("/users/favorite-books")
                        .principal(principal)
                        .param("bookId", Integer.toString(book.getBookId())))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/users/favorite-books")
                    .principal(principal)
                    .param("bookId", Integer.toString(book.getBookId())))
                .andExpect(status().isNoContent());

        //Attempt to delete a book which is not in the favorites set
        mockMvc.perform(delete("/users/favorite-books")
                    .principal(principal)
                    .param("bookId", Integer.toString(book.getBookId())))
                .andExpect(status().isNotFound());

    }

    private void makeUserAdmin() {
        user.setRole(Role.ADMIN);
        userRepository.save(user);
    }

}
