package com.assessment.order.service;

import com.assessment.order.client.ProductServiceClient;
import com.assessment.order.dto.*;
import com.assessment.order.exception.InsufficientStockException;
import com.assessment.order.exception.InvalidOrderStatusException;
import com.assessment.order.exception.OrderNotFoundException;
import com.assessment.order.model.Order;
import com.assessment.order.model.OrderItem;
import com.assessment.order.model.OrderStatus;
import com.assessment.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private OrderRequest orderRequest;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        OrderItem orderItem = OrderItem.builder()
                .id(1L)
                .productId(1L)
                .productName("Test Product")
                .quantity(2)
                .unitPrice(new BigDecimal("50.00"))
                .subtotal(new BigDecimal("100.00"))
                .build();

        order = Order.builder()
                .id(1L)
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .totalAmount(new BigDecimal("100.00"))
                .status(OrderStatus.PENDING)
                .items(new ArrayList<>(List.of(orderItem)))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        orderItem.setOrder(order);

        OrderItemRequest itemRequest = OrderItemRequest.builder()
                .productId(1L)
                .quantity(2)
                .build();

        orderRequest = OrderRequest.builder()
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .items(List.of(itemRequest))
                .build();

        productResponse = ProductResponse.builder()
                .id(1L)
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("50.00"))
                .stockQuantity(100)
                .category("Electronics")
                .active(true)
                .build();
    }

    @Test
    void getAllOrders_ShouldReturnAllOrders() {
        when(orderRepository.findAll()).thenReturn(Arrays.asList(order));

        List<OrderResponse> result = orderService.getAllOrders();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(order.getCustomerName(), result.get(0).getCustomerName());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void getOrderById_WhenOrderExists_ShouldReturnOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderResponse result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(order.getId(), result.getId());
        assertEquals(order.getCustomerName(), result.getCustomerName());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void getOrderById_WhenOrderNotExists_ShouldThrowException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrderById(1L));
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void getOrdersByCustomerEmail_ShouldReturnOrdersForCustomer() {
        when(orderRepository.findByCustomerEmail("john@example.com"))
                .thenReturn(Arrays.asList(order));

        List<OrderResponse> result = orderService.getOrdersByCustomerEmail("john@example.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("john@example.com", result.get(0).getCustomerEmail());
        verify(orderRepository, times(1)).findByCustomerEmail("john@example.com");
    }

    @Test
    void getOrdersByStatus_ShouldReturnOrdersWithStatus() {
        when(orderRepository.findByStatus(OrderStatus.PENDING))
                .thenReturn(Arrays.asList(order));

        List<OrderResponse> result = orderService.getOrdersByStatus(OrderStatus.PENDING);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(OrderStatus.PENDING, result.get(0).getStatus());
        verify(orderRepository, times(1)).findByStatus(OrderStatus.PENDING);
    }

    @Test
    void createOrder_WithValidRequest_ShouldCreateOrder() {
        when(productServiceClient.getProduct(1L)).thenReturn(productResponse);
        when(productServiceClient.checkStock(1L, 2)).thenReturn(true);
        doNothing().when(productServiceClient).decreaseStock(anyLong(), anyInt());
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponse result = orderService.createOrder(orderRequest);

        assertNotNull(result);
        assertEquals(order.getCustomerName(), result.getCustomerName());
        verify(productServiceClient, times(1)).getProduct(1L);
        verify(productServiceClient, times(1)).checkStock(1L, 2);
        verify(productServiceClient, times(1)).decreaseStock(1L, 2);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_WithInsufficientStock_ShouldThrowException() {
        when(productServiceClient.getProduct(1L)).thenReturn(productResponse);
        when(productServiceClient.checkStock(1L, 2)).thenReturn(false);

        assertThrows(InsufficientStockException.class, () -> orderService.createOrder(orderRequest));
        verify(productServiceClient, times(1)).getProduct(1L);
        verify(productServiceClient, times(1)).checkStock(1L, 2);
        verify(productServiceClient, never()).decreaseStock(anyLong(), anyInt());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_ToConfirmed_ShouldUpdateStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponse result = orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED);

        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_WhenOrderNotExists_ShouldThrowException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED));
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_FromCancelled_ShouldThrowException() {
        order.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStatusException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED));
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_FromDelivered_ShouldThrowException() {
        order.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStatusException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.CANCELLED));
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_ShouldCancelAndRestoreStock() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        doNothing().when(productServiceClient).increaseStock(anyLong(), anyInt());

        orderService.cancelOrder(1L);

        verify(orderRepository, times(1)).findById(1L);
        verify(productServiceClient, times(1)).increaseStock(1L, 2);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void cancelOrder_WhenOrderNotExists_ShouldThrowException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.cancelOrder(1L));
        verify(orderRepository, times(1)).findById(1L);
        verify(productServiceClient, never()).increaseStock(anyLong(), anyInt());
    }

    @Test
    void getAllOrders_WhenEmpty_ShouldReturnEmptyList() {
        when(orderRepository.findAll()).thenReturn(new ArrayList<>());

        List<OrderResponse> result = orderService.getAllOrders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void getOrdersByCustomerEmail_WhenNoOrders_ShouldReturnEmptyList() {
        when(orderRepository.findByCustomerEmail("unknown@example.com"))
                .thenReturn(new ArrayList<>());

        List<OrderResponse> result = orderService.getOrdersByCustomerEmail("unknown@example.com");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(orderRepository, times(1)).findByCustomerEmail("unknown@example.com");
    }
}
