package com.bookstore.integration;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.enums.Role;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.*;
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
class OrderAndOrderItemsIntegrationTests extends BaseIntegrationTest {

    private MockMvc mockMvc;
    private final CustomFaker faker = new CustomFaker();

    @Autowired
    private UserService userService;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;

    private User user;
    private Cart cart;
    private List<CartItem> cartItems;

    @BeforeEach
    void setUp(WebApplicationContext wac) {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .build();

        user = userRepository.save(faker.user().generateUser());
        cart = cartRepository.save(faker.cart().generateCart(user));
        Genre genre = genreRepository.save(faker.genre().generateGenre());
        cartItems = cartItemRepository.saveAll(faker.collection(
                    () -> faker.cartItem().generateCartItem(cart, bookRepository.save(faker.bookProvider().generateBook(genre))))
                .len(3,5)
                .generate());
    }

    @Test
    void createOrderTest() throws Exception {

        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        OrderRequestDTO postRequest = faker.order().generatePostRequest();

        MvcResult response = mockMvc.perform(post("/orders")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        String location = response.getResponse().getHeader("Location");
        assertNotNull(location);
        //Test if the cart items were deleted after the order placement
        assertTrue(cartItemRepository.findCartItemDTOsByCartId(cart.getCartId()).isEmpty());

        response = mockMvc.perform(get(location))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderItems.length()").value(cartItems.size()))
                .andReturn();

        OrderResponseDTO orderDTO = (OrderResponseDTO) getJSONObject(
                response.getResponse().getContentAsString(), OrderResponseDTO.class);
        assertNotNull(orderDTO);

        //Attempt to place an order while the cart is empty
        mockMvc.perform(post("/orders")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateOrderTest() throws Exception {

        user.setRole(Role.ADMIN);
        userRepository.save(user);
        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        Order order = orderRepository.save(faker.order().generateOrder(user));

        OrderRequestDTO putRequest = faker.order().generatePutRequest(order.getOrderId());

        mockMvc.perform(put("/orders")
                    .principal(principal)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(putRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(putRequest.getStatus().toString()))
                .andExpect(jsonPath("$.shippingAddress").value(putRequest.getShippingAddress()))
                .andExpect(jsonPath("$.billingAddress").value(putRequest.getBillingAddress()));
    }

    @Test
    void deleteOrderTest() throws Exception {

        user.setRole(Role.ADMIN);
        userRepository.save(user);
        Principal principal = createPrincipal(userService.loadUserByUsername(user.getUsername()));

        Genre genre = genreRepository.save(faker.genre().generateGenre());
        Order order = orderRepository.save(faker.order().generateOrder(user));
        OrderItem orderItem = orderItemRepository.save(faker.orderItem().generateOrderItem(order, bookRepository.save(faker.bookProvider().generateBook(genre))));

        mockMvc.perform(delete("/orders/{orderId}", order.getOrderId())
                        .principal(principal))
                .andExpect(status().isNoContent());

        assertFalse(orderRepository.existsById(order.getOrderId()));
        assertFalse(orderItemRepository.existsById(orderItem.getOrderItemId()));
    }
}
