package com.bookstore.integration;

import com.bookstore.data.fakers.*;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.*;
import com.bookstore.services.interfaces.IUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static com.bookstore.util.JSONHelperClass.getJSONObject;
import static com.bookstore.util.JSONHelperClass.toJson;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookIntegrationTests extends BaseIntegrationTest{

    private MockMvc mockMvc;
    private final CustomFaker faker = new CustomFaker();

    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private IUserService userService;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private UserRepository userRepository;

    private Genre genre;

    @BeforeEach
    void setUp(WebApplicationContext wac) {

        mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .build();

        genre = genreRepository.save(faker.genre().generateGenre());
    }

    @Test
    @WithMockUser(authorities = {"USER"})
    void getAllBooksTest() throws Exception {

        mockMvc.perform(get("/books")
                    .param("page", "0")
                    .param("size", "3")
                    .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.first").value(true));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void createBookTest() throws Exception {

        BookRequestDTO postRequest = faker.bookProvider().generatePostRequestDTO(genre.getGenreId());

        MvcResult response = mockMvc.perform(post("/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(postRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        String location = response.getResponse().getHeader("Location");
        assertNotNull(location);

        response = mockMvc.perform(get(location))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        BookResponseDTO bookDTO = (BookResponseDTO) getJSONObject(
                response.getResponse().getContentAsString(), BookResponseDTO.class);

        assertNotNull(bookDTO);
        assertTrue(bookRepository.existsById(bookDTO.bookId()));

        //Attempt to add the same book twice
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void updateBookTest() throws Exception {

        Book book = bookRepository.save(faker.bookProvider().generateBook(genre));

        BookRequestDTO putRequest = faker.bookProvider().generatePutRequestDTO(book.getBookId(), genre.getGenreId());

        mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(putRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookId").value(putRequest.getBookId()))
                .andExpect(jsonPath("$.title").value(putRequest.getTitle()))
                .andExpect(jsonPath("$.author").value(putRequest.getAuthor()))
                .andExpect(jsonPath("$.price").value(putRequest.getPrice()))
                .andExpect(jsonPath("$.available").value(putRequest.isAvailable()))
                .andExpect(jsonPath("$.genreId").value(putRequest.getGenreId()))
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$.publicationYear").value(putRequest.getPublicationYear().toString()))
                .andExpect(jsonPath("$.publisher").value(putRequest.getPublisher()));

    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void deleteFavoriteBookTest() throws Exception {

        Book book = bookRepository.save(faker.bookProvider().generateBook(genre));

        User user = userRepository.save(faker.user().generateUser());
        userService.addFavouriteBook(user.getUsername(), book.getBookId());

        mockMvc.perform(delete("/books/{bookId}", book.getBookId()))
                .andExpect(status().isNoContent());

        assertFalse(user.getFavoriteBooks().contains(book));
        assertFalse(bookRepository.existsById(book.getBookId()));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void deleteCartItemsWhenDeletingBookTest() throws Exception {

        Book book = bookRepository.save(faker.bookProvider().generateBook(genre));
        User user = userRepository.save(faker.user().generateUser());

        Cart cart = cartRepository.save(faker.cart().generateCart(user));
        CartItem cartItem = cartItemRepository.save(faker.cartItem().generateCartItem(cart, book));

        mockMvc.perform(delete("/books/{bookId}", book.getBookId()))
                .andExpect(status().isNoContent());

        assertFalse(cartItemRepository.existsById(cartItem.getCartItemId()));
        assertFalse(bookRepository.existsById(book.getBookId()));
    }
}
