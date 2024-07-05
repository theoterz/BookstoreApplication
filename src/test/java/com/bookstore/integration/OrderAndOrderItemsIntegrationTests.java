package com.bookstore.integration;

import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.models.entities.*;
import com.bookstore.repositories.*;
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

import java.util.List;

import static com.bookstore.util.JSONHelperClass.getJSONObject;
import static com.bookstore.util.JSONHelperClass.toJson;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderAndOrderItemsIntegrationTests extends BaseIntegrationTest {

    private MockMvc mockMvc;
    private final CustomFaker faker = new CustomFaker();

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
    @WithMockUser(authorities = {"USER"})
    void createOrderTest() throws Exception {
        OrderRequestDTO postRequest = faker.order().generatePostRequest(cart.getCartId());

        MvcResult response = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        String location = response.getResponse().getHeader("Location");
        assertNotNull(location);
        //Test if the cart items were deleted after the order placement
        assertTrue(cartItemRepository.findCartItemDTOsByCartId(postRequest.getCartId()).isEmpty());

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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void updateOrderTest() throws Exception {

        Order order = orderRepository.save(faker.order().generateOrder(user));

        OrderRequestDTO putRequest = faker.order().generatePutRequest(order.getOrderId());

        mockMvc.perform(put("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(putRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(putRequest.getStatus().toString()))
                .andExpect(jsonPath("$.shippingAddress").value(putRequest.getShippingAddress()))
                .andExpect(jsonPath("$.billingAddress").value(putRequest.getBillingAddress()));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void deleteOrderTest() throws Exception {

        Genre genre = genreRepository.save(faker.genre().generateGenre());
        Order order = orderRepository.save(faker.order().generateOrder(user));
        OrderItem orderItem = orderItemRepository.save(faker.orderItem().generateOrderItem(order, bookRepository.save(faker.bookProvider().generateBook(genre))));

        mockMvc.perform(delete("/orders/{orderId}", order.getOrderId()))
                .andExpect(status().isNoContent());

        assertFalse(orderRepository.existsById(order.getOrderId()));
        assertFalse(orderItemRepository.existsById(orderItem.getOrderItemId()));
    }
}
