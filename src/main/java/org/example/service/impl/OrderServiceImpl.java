package org.example.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.Order;
import org.example.model.Product;
import org.example.repository.OrderRepository;
import org.example.repository.ProductRepository;
import org.example.service.interfaces.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    private final ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public OrderServiceImpl(OrderRepository orderRepository, ProductRepository productRepository){
        this.orderRepository=orderRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Order getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Заказ не найден с id: " + orderId));
        try {
            String jsonOrder = objectMapper.writeValueAsString(order);
            System.out.println("Заказ получен в формате JSON: " + jsonOrder);
        } catch (JsonProcessingException e) {
            System.err.println("Ошибка при преобразовании заказа в JSON");
        }

        return order;
    }

    @Override
public Order createOrder(Order order) {
    order.setOrderDate(LocalDateTime.now());

    List<Product> managedProducts = new ArrayList<>();
    BigDecimal total = BigDecimal.ZERO;

    for (Product product : order.getProducts()) {
        Product managedProduct = productRepository.findById(product.getProductId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Товар не найден с id: " + product.getProductId()));

        if (managedProduct.getQuantityInStock() < 1) {
            throw new IllegalArgumentException(
                    "Товар недоступен: " + managedProduct.getName());
        }

        total = total.add(managedProduct.getPrice());
        managedProduct.setQuantityInStock(managedProduct.getQuantityInStock() - 1);

        managedProducts.add(managedProduct);
    }

    order.setProducts(managedProducts);
    order.setTotalPrice(total);

    try {
        String jsonOrder = objectMapper.writeValueAsString(order);
        System.out.println("Создаётся заказ (JSON): " + jsonOrder);
    } catch (JsonProcessingException e) {
        System.err.println("Ошибка при сериализации заказа");
    }

    return orderRepository.save(order);
}

    @Override
    public Order updateOrderStatus(Long orderId, String status) {
          return orderRepository.findById(orderId)
                .map(order -> {
                    order.setOrderStatus(status);
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new NoSuchElementException("Заказ не найден с id: " + orderId));
    }

    @Override
    public void cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        if ("CANCELLED".equals(order.getOrderStatus())) {
            throw new IllegalStateException("Заказ уже отменён");
        }

        for (Product product : order.getProducts()) {
            product.setQuantityInStock(product.getQuantityInStock() + 1);
        }

        order.setOrderStatus("CANCELLED");
        orderRepository.save(order);
    }
}