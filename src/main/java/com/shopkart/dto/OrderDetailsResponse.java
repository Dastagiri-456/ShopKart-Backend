
package com.shopkart.dto;

import java.time.LocalDateTime;
import java.util.List;
import com.shopkart.entity.OrderStatus;

public class OrderDetailsResponse {

    private int orderId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private LocalDateTime orderDate;
    private double totalAmount;
    private OrderStatus status;
    private List<OrderItemResponse> items;

    public OrderDetailsResponse(
            int orderId,
            String customerName,
            String customerEmail,
            String customerPhone,
            LocalDateTime orderDate,
            double totalAmount,
            OrderStatus status,
            List<OrderItemResponse> items) {

        this.orderId = orderId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.items = items;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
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

    public List<OrderItemResponse> getItems() {
        return items;
    }
}
