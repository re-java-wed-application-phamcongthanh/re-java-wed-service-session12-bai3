package com.example.orderapi.controller;

import com.example.orderapi.model.Order;
import com.example.orderapi.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void getAllOrders_ShouldReturnHttp200AndJsonArray() throws Exception {
        List<Order> orders = List.of(
                new Order(1L, "Nguyen Van A", "Laptop", 1, 15000000.0),
                new Order(2L, "Tran Thi B", "Mouse", 2, 400000.0)
        );

        when(orderService.getAllOrders()).thenReturn(orders);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].customerName").value("Nguyen Van A"));
    }

    @Test
    void getOrderById_WhenFound_ShouldReturnHttp200() throws Exception {
        Order order = new Order(1L, "Nguyen Van A", "Laptop", 1, 15000000.0);

        when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.customerName").value("Nguyen Van A"))
                .andExpect(jsonPath("$.product").value("Laptop"));
    }

    @Test
    void getOrderById_WhenNotFound_ShouldReturnHttp404() throws Exception {
        when(orderService.getOrderById(999L))
                .thenThrow(new RuntimeException("Order not found with id = 999"));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postOrder_ShouldReturnHttp201AndBodyContainsId() throws Exception {
        Order request = new Order(null, "Le Van C", "Keyboard", 1, 800000.0);
        Order response = new Order(1L, "Le Van C", "Keyboard", 1, 800000.0);

        when(orderService.addOrder(any(Order.class))).thenReturn(response);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.customerName").value("Le Van C"))
                .andExpect(jsonPath("$.product").value("Keyboard"));
    }
}
