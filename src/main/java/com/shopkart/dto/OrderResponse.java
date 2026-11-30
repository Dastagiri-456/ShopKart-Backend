
package com.shopkart.dto;

import java.time.LocalDateTime;
import com.shopkart.entity.OrderStatus;

public class OrderResponse {

    private int orderId;
    private LocalDateTime orderDate;
    private double totalAmount;
    private OrderStatus status;

    public OrderResponse(int orderId, LocalDateTime orderDate,
            double totalAmount, OrderStatus status) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
