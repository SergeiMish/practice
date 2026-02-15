package org.example.practice.service;

import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.model.Order;
import org.example.practice.model.StatusOrder;
import org.example.practice.model.User;
import org.example.practice.repository.OrderRepository;
import org.example.practice.repository.UserRepository;
import org.example.practice.service.interfaces.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class OrderServiceImplTest {

    @MockBean
    private OrderRepository orderRepository;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private OrderService orderService;

    private User user;
    private Order order;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("John");
        user.setEmail("john@example.com");

        order = new Order();
        order.setId(1L);
        order.setAmount(100.0);
        order.setStatus(StatusOrder.PENDING);
        order.setUser(user);
    }

    @Test
    void createOrder_UserExists_SavesAndReturnsOrder() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderService.createOrder(order);

        assertThat(result.getAmount()).isEqualTo(100.0);
        assertThat(result.getStatus()).isEqualTo(StatusOrder.PENDING);
        verify(orderRepository).save(order);
    }

    @Test
    void createOrder_UserNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(order))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void getOrderById_Exists_ReturnsOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        var result = orderService.getOrderById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getAmount()).isEqualTo(100.0);
    }

    @Test
    void getOrdersByUserId_ReturnsOrderList() {
        when(orderRepository.findByUserId(1L)).thenReturn(java.util.List.of(order));

        var result = orderService.getOrdersByUserId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmount()).isEqualTo(100.0);
    }

    @Test
    void updateOrderStatus_Exists_UpdatesAndReturns() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order updated = orderService.updateOrderStatus(1L, StatusOrder.DELIVERED);

        assertThat(updated.getStatus()).isEqualTo(StatusOrder.DELIVERED);
        verify(orderRepository).save(order);
    }

    @Test
    void deleteOrder_Exists_CallsDelete() {
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        orderService.deleteOrder(1L);

        verify(orderRepository).deleteById(1L);
    }

    @Test
    void deleteOrder_NotFound_ThrowsException() {
        when(orderRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> orderService.deleteOrder(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Order not found");
    }
}