package org.example.service.interfaces;

import org.example.model.Order;

public interface OrderService {

    Order getOrderById(Long orderId);

    Order createOrder(Order order);

    Order updateOrderStatus(Long orderId, String status);

    void cancelOrder(Long orderId);
}