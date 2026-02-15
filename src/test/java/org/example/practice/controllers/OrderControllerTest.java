package org.example.practice.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.practice.model.Order;
import org.example.practice.model.StatusOrder;
import org.example.practice.service.interfaces.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = org.example.practice.controllers.OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void getOrderById_Exists_ReturnsOrder() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setAmount(100.0);
        order.setStatus(StatusOrder.CONFIRMED);

        when(orderService.getOrderById(1L)).thenReturn(java.util.Optional.of(order));

        mockMvc.perform(get("/api/orders/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(100.0))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    public void getOrdersByUserId_ReturnsOrders() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setAmount(150.0);
        order.setStatus(StatusOrder.SHIPPED);

        when(orderService.getOrdersByUserId(1L)).thenReturn(List.of(order));

        mockMvc.perform(get("/api/orders/user/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].amount").value(150.0))
                .andExpect(jsonPath("$[0].status").value("SHIPPED"));
    }

    @Test
    public void createOrder_ValidInput_ReturnsCreated() throws Exception {
        Order order = new Order();
        order.setAmount(200.0);
        order.setStatus(StatusOrder.PENDING);

        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setAmount(200.0);
        savedOrder.setStatus(StatusOrder.PENDING);

        when(orderService.createOrder(any(Order.class))).thenReturn(savedOrder);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(200.0));
    }

    @Test
    public void updateOrderStatus_ValidStatus_UpdatesAndReturns() throws Exception {
        Order updatedOrder = new Order();
        updatedOrder.setId(1L);
        updatedOrder.setAmount(100.0);
        updatedOrder.setStatus(StatusOrder.DELIVERED);

        when(orderService.updateOrderStatus(eq(1L), any(StatusOrder.class))).thenReturn(updatedOrder);

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"DELIVERED\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
    }


    @Test
    public void deleteOrder_Exists_ReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());
    }
}