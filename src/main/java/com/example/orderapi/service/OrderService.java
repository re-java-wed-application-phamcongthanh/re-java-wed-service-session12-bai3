package com.example.orderapi.service;

import com.example.orderapi.model.Order;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final List<Order> orders = new ArrayList<>();
    private Long nextId = 1L;

    public List<Order> getAllOrders() {
        return orders;
    }

    public Order getOrderById(Long id) {
        return findOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id = " + id));
    }

    public Order addOrder(Order order) {
        order.setId(nextId++);
        orders.add(order);
        return order;
    }

    public Order updateOrder(Long id, Order updatedOrder) {
        Order existingOrder = getOrderById(id);

        existingOrder.setCustomerName(updatedOrder.getCustomerName());
        existingOrder.setProduct(updatedOrder.getProduct());
        existingOrder.setQuantity(updatedOrder.getQuantity());
        existingOrder.setTotalAmount(updatedOrder.getTotalAmount());

        return existingOrder;
    }

    public void deleteOrder(Long id) {
        Order existingOrder = getOrderById(id);
        orders.remove(existingOrder);
    }

    private Optional<Order> findOrderById(Long id) {
        return orders.stream()
                .filter(order -> order.getId().equals(id))
                .findFirst();
    }

    // Dùng cho unit test để bảo đảm mỗi test có dữ liệu sạch.
    public void clearDataForTest() {
        orders.clear();
        nextId = 1L;
    }
}
