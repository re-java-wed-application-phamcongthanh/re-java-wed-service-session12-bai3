package com.example.orderapi.service;

import com.example.orderapi.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
        orderService.clearDataForTest();
    }

    @Test
    void getAllOrders_ReturnNonEmptyList() {
        orderService.addOrder(new Order(null, "Nguyen Van A", "Laptop", 1, 15000000.0));

        List<Order> orders = orderService.getAllOrders();

        assertThat(orders).isNotEmpty();
        assertThat(orders).hasSize(1);
    }

    @Test
    void getOrderById_Found() {
        Order createdOrder = orderService.addOrder(
                new Order(null, "Nguyen Van A", "Laptop", 1, 15000000.0)
        );

        Order result = orderService.getOrderById(createdOrder.getId());

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(createdOrder.getId());
        assertThat(result.getCustomerName()).isEqualTo("Nguyen Van A");
        assertThat(result.getProduct()).isEqualTo("Laptop");
    }

    @Test
    void getOrderById_NotFound_ThrowException() {
        assertThatThrownBy(() -> orderService.getOrderById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Order not found with id = 999");
    }

    @Test
    void addOrder_Success() {
        Order order = new Order(null, "Tran Thi B", "Mouse", 2, 400000.0);

        Order result = orderService.addOrder(order);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCustomerName()).isEqualTo("Tran Thi B");
        assertThat(orderService.getAllOrders()).hasSize(1);
    }

    @Test
    void updateOrder_Success() {
        Order createdOrder = orderService.addOrder(
                new Order(null, "Nguyen Van A", "Laptop", 1, 15000000.0)
        );

        Order updatedData = new Order(null, "Nguyen Van A Updated", "MacBook", 2, 50000000.0);

        Order result = orderService.updateOrder(createdOrder.getId(), updatedData);

        assertThat(result.getId()).isEqualTo(createdOrder.getId());
        assertThat(result.getCustomerName()).isEqualTo("Nguyen Van A Updated");
        assertThat(result.getProduct()).isEqualTo("MacBook");
        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getTotalAmount()).isEqualTo(50000000.0);
    }

    @Test
    void deleteOrder_RemovesElement() {
        Order firstOrder = orderService.addOrder(
                new Order(null, "Nguyen Van A", "Laptop", 1, 15000000.0)
        );
        orderService.addOrder(new Order(null, "Tran Thi B", "Mouse", 2, 400000.0));

        assertThat(orderService.getAllOrders()).hasSize(2);

        orderService.deleteOrder(firstOrder.getId());

        assertThat(orderService.getAllOrders()).hasSize(1);
        assertThat(orderService.getAllOrders())
                .extracting(Order::getId)
                .doesNotContain(firstOrder.getId());
    }
}
