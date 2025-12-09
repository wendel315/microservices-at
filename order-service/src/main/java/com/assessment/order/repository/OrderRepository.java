package com.assessment.order.repository;

import com.assessment.order.model.Order;
import com.assessment.order.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerEmail(String customerEmail);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCustomerEmailAndStatus(String customerEmail, OrderStatus status);
}
