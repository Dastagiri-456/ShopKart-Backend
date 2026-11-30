package com.shopkart.service;
import org.springframework.stereotype.Service;
import com.shopkart.dto.OrderDetailsResponse;
import com.shopkart.dto.OrderItemResponse;
import com.shopkart.repository.OrderRepository;
import com.shopkart.repository.OrderItemRepository;
import com.shopkart.repository.CartRepository;
import com.shopkart.repository.CartItemRepository;
import com.shopkart.repository.ProductRepository;
import com.shopkart.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import com.shopkart.entity.OrderStatus;
import org.springframework.transaction.annotation.Transactional;
import com.shopkart.entity.User;
import com.shopkart.entity.Cart;
import com.shopkart.entity.CartItem;
import com.shopkart.entity.Order;
import com.shopkart.entity.OrderItem;
import com.shopkart.dto.OrderResponse;
import java.util.ArrayList;
import com.shopkart.entity.Product;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

@Transactional
public String placeOrder(String email) {

    // 1. Find customer
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // 2. Find customer's cart
    Cart cart = cartRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Cart not found"));

    // 3. Get cart items
    List<CartItem> cartItems =
            cartItemRepository.findByCartCartId(cart.getCartId());

    if (cartItems.isEmpty()) {
        throw new RuntimeException("Cart is empty");
    }

    double totalAmount = 0;

    // 4. Check stock and calculate total
    for (CartItem cartItem : cartItems) {

        Product product = cartItem.getProduct();

        if (product.getStock() < cartItem.getQuantity()) {
            throw new RuntimeException(
                    "Insufficient stock for " + product.getProductName());
        }

        totalAmount += product.getPrice() * cartItem.getQuantity();
    }

    // 5. Create order
    Order order = new Order();

    order.setUser(user);
    order.setOrderDate(LocalDateTime.now());
    order.setTotalAmount(totalAmount);
    order.setStatus(OrderStatus.PENDING);

    orderRepository.save(order);
    for (CartItem cartItem : cartItems) {

        Product product = cartItem.getProduct();

        OrderItem orderItem = new OrderItem();

        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(cartItem.getQuantity());
        orderItem.setPrice(product.getPrice());

        orderItemRepository.save(orderItem);

        product.setStock(
                product.getStock() - cartItem.getQuantity());

        productRepository.save(product);
    }

    // 7. Clear cart
    cartItemRepository.deleteAll(cartItems);

    return "Order placed successfully";
}
public List<OrderResponse> getUserOrders(String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    List<Order> orders = orderRepository.findByUser(user);

    List<OrderResponse> response = new ArrayList<>();

    for (Order order : orders) {

        OrderResponse dto = new OrderResponse(
                order.getOrderId(),
                order.getOrderDate(),
                order.getTotalAmount(),
                order.getStatus()
        );

        response.add(dto);
    }

    return response;
}
public List<OrderResponse> getAllOrders() {

    List<Order> orders =
            orderRepository.findAllByOrderByOrderDateDesc();

    List<OrderResponse> response = new ArrayList<>();

    for (Order order : orders) {

        OrderResponse dto = new OrderResponse(
                order.getOrderId(),
                order.getOrderDate(),
                order.getTotalAmount(),
                order.getStatus()
        );

        response.add(dto);
    }

    return response;
}
public String updateOrderStatus(int orderId, OrderStatus status) {

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));

    order.setStatus(status);

    orderRepository.save(order);

    return "Order status updated successfully";
}


public OrderDetailsResponse getOrderDetails(int orderId, String email) {

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));

    if (!order.getUser().getEmail().equals(email)) {
        throw new RuntimeException(
                "You are not allowed to view this order");
    }

    List<OrderItem> orderItems =
            orderItemRepository.findByOrderOrderId(orderId);

    List<OrderItemResponse> items = new ArrayList<>();

    for (OrderItem orderItem : orderItems) {

        OrderItemResponse dto = new OrderItemResponse(
                orderItem.getProduct().getProductId(),
                orderItem.getProduct().getProductName(),
                orderItem.getQuantity(),
                orderItem.getPrice()
        );

        items.add(dto);
    }

    return new OrderDetailsResponse(
            order.getOrderId(),
            order.getUser().getFullName(),
            order.getUser().getEmail(),
            order.getUser().getPhone(),
            order.getOrderDate(),
            order.getTotalAmount(),
            order.getStatus(),
            items
    );
}

public OrderDetailsResponse getAdminOrderDetails(int orderId) {

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));

    List<OrderItem> orderItems =
            orderItemRepository.findByOrderOrderId(orderId);

    List<OrderItemResponse> items = new ArrayList<>();

    for (OrderItem orderItem : orderItems) {

        OrderItemResponse dto = new OrderItemResponse(
                orderItem.getProduct().getProductId(),
                orderItem.getProduct().getProductName(),
                orderItem.getQuantity(),
                orderItem.getPrice()
        );

        items.add(dto);
    }

    return new OrderDetailsResponse(
            order.getOrderId(),
            order.getUser().getFullName(),
            order.getUser().getEmail(),
            order.getUser().getPhone(),
            order.getOrderDate(),
            order.getTotalAmount(),
            order.getStatus(),
            items
    );
}
}