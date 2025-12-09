package com.assessment.order.exception;

import com.assessment.order.model.OrderStatus;

public class InvalidOrderStatusException extends RuntimeException {

    public InvalidOrderStatusException(OrderStatus currentStatus, OrderStatus targetStatus) {
        super("Cannot change order status from " + currentStatus + " to " + targetStatus);
    }
}
