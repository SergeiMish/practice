package org.example.practice.service.interfaces;

import org.example.practice.model.Order;
import org.example.practice.model.StatusOrder;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order createOrder(Order order);

    Optional<Order> getOrderById(Long id);

    List<Order> getOrdersByUserId(Long userId);  // Полезно: все заказы пользователя

    Order updateOrderStatus(Long id, StatusOrder status);  // Часто обновляют только статус

    void deleteOrder(Long id);
}
