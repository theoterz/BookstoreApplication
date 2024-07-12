package com.bookstore.controllertests;

import com.bookstore.controllers.ControllerExceptionHandler;
import com.bookstore.controllers.OrdersController;
import com.bookstore.data.fakers.CustomFaker;
import com.bookstore.enums.Status;
import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.dtos.requestdtos.OrderRequestDTO;
import com.bookstore.models.dtos.responsedtos.OrderResponseDTO;
import com.bookstore.services.interfaces.IOrderService;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)

@AutoConfigureMockMvc
class OrdersControllerTests {

    @MockBean
    private Principal mockPrincipal;
    @MockBean
    private IOrderService orderService;

    private MockMvc mockMvc;
    private OrderRequestDTO orderDTO;
    private OrderRequestDTO postDTO;
    private OrderResponseDTO orderResponseDTO;
    private final CustomFaker faker = new CustomFaker();

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new OrdersController(orderService))
                .setControllerAdvice(ControllerExceptionHandler.class)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        orderResponseDTO = OrderResponseDTO
                .builder()
                .orderId(1)
                .build();

        postDTO = faker.order().generatePostRequest();

        orderDTO = faker.order().generatePutRequest(orderResponseDTO.getOrderId());
    }

    @Test
    @DisplayName("Get All Orders")
    void getAllOrders() throws Exception {

        var orderList = List.of(orderResponseDTO);
        Pageable pageable = PageRequest.of(0, 2);
        Page<OrderResponseDTO> page = new PageImpl<>(orderList, pageable, orderList.size());

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        ObjectWriter ow = mapper.writer().withDefaultPrettyPrinter();
        String expectedResponse = ow.writeValueAsString(page);

        doReturn(page).when(orderService).getAllOrders(any(Pageable.class));
        doReturn("username").when(mockPrincipal).getName();

        mockMvc.perform(get("/orders")
                        .principal(mockPrincipal)
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedResponse));
    }

    @Test
    @DisplayName("Get Orders By User")
    void getOrdersByUser() throws Exception {

        var orderList = List.of(orderResponseDTO);
        Pageable pageable = PageRequest.of(0, 2);
        Page<OrderResponseDTO> page = new PageImpl<>(orderList, pageable, orderList.size());

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        ObjectWriter ow = mapper.writer().withDefaultPrettyPrinter();
        String expectedResponse = ow.writeValueAsString(page);

        doReturn("username").when(mockPrincipal).getName();
        doReturn(page).when(orderService).getOrdersByUser(any(Pageable.class), anyString());

        mockMvc.perform(get("/orders/user")
                        .principal(mockPrincipal)
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedResponse));
    }

    @Test
    @DisplayName("Get Order By Id")
    void getOrderById() throws Exception {

        doReturn(orderResponseDTO).when(orderService).getOrderById(orderResponseDTO.getOrderId());

        mockMvc.perform(get("/orders/{id}", orderResponseDTO.getOrderId()))
                .andExpect(status().isOk())
                .andExpect(content().json(toJson(orderResponseDTO)));
    }

    @Test
    @DisplayName("Get Order By Id - NOT FOUND")
    void getOrderByIdThrowsNoSuchElementException() throws Exception {

        doThrow(NoSuchElementException.class).when(orderService).getOrderById(1);

        mockMvc.perform(get("/orders/{id}", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Create Order")
    void createOrder() throws Exception {

        doReturn("username").when(mockPrincipal).getName();
        doReturn(postDTO).when(orderService).createOrder(any(), anyString());

        mockMvc.perform(post("/orders")
                        .principal(mockPrincipal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(postDTO)));
    }

    @Test
    @DisplayName("Create Order - EMPTY CART")
    void createOrderThrowsNoEntityInListException() throws Exception {

        doReturn("username").when(mockPrincipal).getName();
        doThrow(NoEntityInListException.class).when(orderService).createOrder(any(), anyString());

        mockMvc.perform(post("/orders")
                        .principal(mockPrincipal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(postDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Create Order - VALIDATION ERROR")
    void createOrderThrowsMethodArgumentNotValidException() throws Exception {

        OrderRequestDTO notValidOrderDTO = OrderRequestDTO
                .builder()
                .orderId(1)
                .status(Status.PROCESSING)
                .build();

        mockMvc.perform(post("/orders")
                        .principal(mockPrincipal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidOrderDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(4));
    }

    @Test
    @DisplayName("Update Order")
    void updateOrder() throws Exception {
        doReturn(orderDTO).when(orderService).updateOrder(orderDTO);

        mockMvc.perform(put("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(orderDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(toJson(orderDTO)));
    }

    @Test
    @DisplayName("Update Order - VALIDATION ERROR")
    void updateOrderThrowsMethodArgumentNotValidException() throws Exception {

        OrderRequestDTO notValidOrderDTO = OrderRequestDTO
                .builder()
                .build();

        mockMvc.perform(put("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(notValidOrderDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(4));
    }
}
