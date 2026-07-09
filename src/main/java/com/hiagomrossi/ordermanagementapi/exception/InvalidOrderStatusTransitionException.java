package com.hiagomrossi.ordermanagementapi.exception;

import com.hiagomrossi.ordermanagementapi.enums.OrderStatus;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(OrderStatus currentStatus, OrderStatus nextStatus) {
        super("Cannot change order status from " + currentStatus + " to " + nextStatus);
    }
}
