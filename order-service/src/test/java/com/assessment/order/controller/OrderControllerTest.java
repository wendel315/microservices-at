package com.assessment.order.controller;

import com.assessment.order.dto.OrderItemRequest;
import com.assessment.order.dto.OrderItemResponse;
import com.assessment.order.dto.OrderRequest;
import com.assessment.order.dto.OrderResponse;
import com.assessment.order.exception.OrderNotFoundException;
import com.assessment.order.model.OrderStatus;
import com.assessment.order.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private OrderResponse orderResponse;
    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        OrderItemResponse itemResponse = OrderItemResponse.builder()
                .id(1L)
                .productId(1L)
                .productName("Test Product")
                .quantity(2)
                .unitPrice(new BigDecimal("50.00"))
                .subtotal(new BigDecimal("100.00"))
                .build();

        orderResponse = OrderResponse.builder()
                .id(1L)
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .totalAmount(new BigDecimal("100.00"))
                .status(OrderStatus.PENDING)
                .items(List.of(itemResponse))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        OrderItemRequest itemRequest = OrderItemRequest.builder()
                .productId(1L)
                .quantity(2)
                .build();

        orderRequest = OrderRequest.builder()
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .items(List.of(itemRequest))
                .build();
    }

    @Test
    void getAllOrders_ShouldReturnOrderList() throws Exception {
        when(orderService.getAllOrders()).thenReturn(Arrays.asList(orderResponse));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].customerName").value("John Doe"));

        verify(orderService, times(1)).getAllOrders();
    }

    @Test
    void getAllOrders_WhenEmpty_ShouldReturnEmptyList() throws Exception {
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(orderService, times(1)).getAllOrders();
    }

    @Test
    void getOrderById_WhenExists_ShouldReturnOrder() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(orderResponse);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("John Doe"));

        verify(orderService, times(1)).getOrderById(1L);
    }

    @Test
    void getOrderById_WhenNotExists_ShouldReturnNotFound() throws Exception {
        when(orderService.getOrderById(999L)).thenThrow(new OrderNotFoundException(999L));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound());

        verify(orderService, times(1)).getOrderById(999L);
    }

    @Test
    void getOrdersByCustomerEmail_ShouldReturnOrders() throws Exception {
        when(orderService.getOrdersByCustomerEmail("john@example.com"))
                .thenReturn(Arrays.asList(orderResponse));

        mockMvc.perform(get("/api/orders/customer").param("email", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].customerEmail").value("john@example.com"));

        verify(orderService, times(1)).getOrdersByCustomerEmail("john@example.com");
    }

    @Test
    void getOrdersByStatus_ShouldReturnOrders() throws Exception {
        when(orderService.getOrdersByStatus(OrderStatus.PENDING))
                .thenReturn(Arrays.asList(orderResponse));

        mockMvc.perform(get("/api/orders/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(orderService, times(1)).getOrdersByStatus(OrderStatus.PENDING);
    }

    @Test
    void createOrder_WithValidRequest_ShouldCreateOrder() throws Exception {
        when(orderService.createOrder(any(OrderRequest.class))).thenReturn(orderResponse);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("John Doe"));

        verify(orderService, times(1)).createOrder(any(OrderRequest.class));
    }

    @Test
    void createOrder_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {
        OrderRequest invalidRequest = OrderRequest.builder()
                .customerName("")
                .customerEmail("invalid-email")
                .items(Collections.emptyList())
                .build();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(any(OrderRequest.class));
    }

    @Test
    void updateOrderStatus_WithValidStatus_ShouldUpdateStatus() throws Exception {
        orderResponse.setStatus(OrderStatus.CONFIRMED);
        when(orderService.updateOrderStatus(eq(1L), eq(OrderStatus.CONFIRMED)))
                .thenReturn(orderResponse);

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CONFIRMED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(orderService, times(1)).updateOrderStatus(1L, OrderStatus.CONFIRMED);
    }

    @Test
    void updateOrderStatus_WhenOrderNotExists_ShouldReturnNotFound() throws Exception {
        when(orderService.updateOrderStatus(eq(999L), any(OrderStatus.class)))
                .thenThrow(new OrderNotFoundException(999L));

        mockMvc.perform(put("/api/orders/999/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CONFIRMED"))))
                .andExpect(status().isNotFound());

        verify(orderService, times(1)).updateOrderStatus(eq(999L), any(OrderStatus.class));
    }

    @Test
    void cancelOrder_WhenExists_ShouldReturnNoContent() throws Exception {
        doNothing().when(orderService).cancelOrder(1L);

        mockMvc.perform(put("/api/orders/1/cancel"))
                .andExpect(status().isNoContent());

        verify(orderService, times(1)).cancelOrder(1L);
    }

    @Test
    void cancelOrder_WhenNotExists_ShouldReturnNotFound() throws Exception {
        doThrow(new OrderNotFoundException(999L)).when(orderService).cancelOrder(999L);

        mockMvc.perform(put("/api/orders/999/cancel"))
                .andExpect(status().isNotFound());

        verify(orderService, times(1)).cancelOrder(999L);
    }
}
