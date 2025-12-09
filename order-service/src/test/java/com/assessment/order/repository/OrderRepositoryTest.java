package com.assessment.order.repository;

import com.assessment.order.model.Order;
import com.assessment.order.model.OrderItem;
import com.assessment.order.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    private Order pendingOrder;
    private Order confirmedOrder;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();

        pendingOrder = Order.builder()
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .totalAmount(new BigDecimal("100.00"))
                .status(OrderStatus.PENDING)
                .items(new ArrayList<>())
                .build();

        OrderItem item1 = OrderItem.builder()
                .productId(1L)
                .productName("Product 1")
                .quantity(2)
                .unitPrice(new BigDecimal("50.00"))
                .subtotal(new BigDecimal("100.00"))
                .build();
        pendingOrder.addItem(item1);

        confirmedOrder = Order.builder()
                .customerName("Jane Doe")
                .customerEmail("jane@example.com")
                .totalAmount(new BigDecimal("200.00"))
                .status(OrderStatus.CONFIRMED)
                .items(new ArrayList<>())
                .build();

        OrderItem item2 = OrderItem.builder()
                .productId(2L)
                .productName("Product 2")
                .quantity(4)
                .unitPrice(new BigDecimal("50.00"))
                .subtotal(new BigDecimal("200.00"))
                .build();
        confirmedOrder.addItem(item2);

        orderRepository.save(pendingOrder);
        orderRepository.save(confirmedOrder);
    }

    @Test
    void findByCustomerEmail_ShouldReturnOrdersForCustomer() {
        List<Order> result = orderRepository.findByCustomerEmail("john@example.com");

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getCustomerName());
    }

    @Test
    void findByCustomerEmail_WhenNoOrders_ShouldReturnEmptyList() {
        List<Order> result = orderRepository.findByCustomerEmail("unknown@example.com");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByStatus_ShouldReturnOrdersWithStatus() {
        List<Order> result = orderRepository.findByStatus(OrderStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals(OrderStatus.PENDING, result.get(0).getStatus());
    }

    @Test
    void findByStatus_WhenNoOrders_ShouldReturnEmptyList() {
        List<Order> result = orderRepository.findByStatus(OrderStatus.CANCELLED);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByCustomerEmailAndStatus_ShouldReturnMatchingOrders() {
        List<Order> result = orderRepository.findByCustomerEmailAndStatus(
                "john@example.com", OrderStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals("john@example.com", result.get(0).getCustomerEmail());
        assertEquals(OrderStatus.PENDING, result.get(0).getStatus());
    }

    @Test
    void findByCustomerEmailAndStatus_WhenNoMatch_ShouldReturnEmptyList() {
        List<Order> result = orderRepository.findByCustomerEmailAndStatus(
                "john@example.com", OrderStatus.CONFIRMED);

        assertTrue(result.isEmpty());
    }

    @Test
    void save_ShouldSetCreatedAtAndUpdatedAt() {
        Order newOrder = Order.builder()
                .customerName("New Customer")
                .customerEmail("new@example.com")
                .totalAmount(new BigDecimal("50.00"))
                .status(OrderStatus.PENDING)
                .items(new ArrayList<>())
                .build();

        Order savedOrder = orderRepository.save(newOrder);

        assertNotNull(savedOrder.getId());
        assertNotNull(savedOrder.getCreatedAt());
        assertNotNull(savedOrder.getUpdatedAt());
    }

    @Test
    void save_WithItems_ShouldPersistItems() {
        Order newOrder = Order.builder()
                .customerName("New Customer")
                .customerEmail("new@example.com")
                .totalAmount(new BigDecimal("75.00"))
                .status(OrderStatus.PENDING)
                .items(new ArrayList<>())
                .build();

        OrderItem item = OrderItem.builder()
                .productId(3L)
                .productName("Product 3")
                .quantity(3)
                .unitPrice(new BigDecimal("25.00"))
                .subtotal(new BigDecimal("75.00"))
                .build();
        newOrder.addItem(item);

        Order savedOrder = orderRepository.save(newOrder);

        assertNotNull(savedOrder.getId());
        assertEquals(1, savedOrder.getItems().size());
        assertNotNull(savedOrder.getItems().get(0).getId());
    }
}
