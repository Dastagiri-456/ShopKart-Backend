
package com.shopkart.controller;

import com.shopkart.entity.OrderStatus;
import com.shopkart.dto.OrderDetailsResponse;
import com.shopkart.dto.OrderResponse;
import com.shopkart.service.OrderService;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.security.Principal;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place")
    public String placeOrder(Principal principal) {

        String email = principal.getName();

        return orderService.placeOrder(email);
    }

    @GetMapping("/my-orders")
    public List<OrderResponse> getMyOrders(Principal principal) {

        String email = principal.getName();

        return orderService.getUserOrders(email);
    }

    @GetMapping("/admin/all")
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @PutMapping("/admin/{orderId}/status")
    public String updateOrderStatus(
            @PathVariable int orderId,
            @RequestParam OrderStatus status) {

        return orderService.updateOrderStatus(orderId, status);
    }

    @GetMapping("/{orderId}/details")
    public OrderDetailsResponse getOrderDetails(
            @PathVariable int orderId,
            Principal principal) {

        String email = principal.getName();

        return orderService.getOrderDetails(orderId, email);
    }
    @GetMapping("/admin/{orderId}/details")
    public OrderDetailsResponse getAdminOrderDetails(
            @PathVariable int orderId) {

        return orderService.getAdminOrderDetails(orderId);
    }
}
