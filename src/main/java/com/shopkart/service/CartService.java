
package com.shopkart.service;

import org.springframework.stereotype.Service;

import com.shopkart.repository.CartRepository;
import com.shopkart.repository.CartItemRepository;
import com.shopkart.repository.ProductRepository;
import com.shopkart.repository.UserRepository;
import com.shopkart.entity.User;
import com.shopkart.entity.Product;
import java.util.Optional;
import com.shopkart.entity.Cart;
import com.shopkart.entity.CartItem;
import java.util.List;
import java.util.ArrayList;
import com.shopkart.dto.CartItemResponse;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }


public String addToCart(String email, int productId, int quantity) {

    if (quantity <= 0) {
        throw new RuntimeException("Quantity must be greater than zero");
    }

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));

    Cart cart = cartRepository.findByUser(user)
            .orElseGet(() -> {
                Cart newCart = new Cart();
                newCart.setUser(user);
                return cartRepository.save(newCart);
            });

    Optional<CartItem> existingItem =
            cartItemRepository.findByCartAndProduct(cart, product);

    if (existingItem.isPresent()) {

        CartItem cartItem = existingItem.get();

        cartItem.setQuantity(cartItem.getQuantity() + quantity);

        cartItemRepository.save(cartItem);

    } else {

        CartItem cartItem = new CartItem();

        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(quantity);

        cartItemRepository.save(cartItem);
    }

    return "Product added to cart successfully";
}


public List<CartItemResponse> getCartItems(String email) {

    // 1. Find user
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // 2. Find user's cart
    Cart cart = cartRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Cart not found"));

    // 3. Get cart items
    List<CartItem> cartItems =
            cartItemRepository.findByCartCartId(cart.getCartId());

    // 4. Create response list
    List<CartItemResponse> response = new ArrayList<>();

    // 5. Convert CartItem into CartItemResponse
    for (CartItem item : cartItems) {

        CartItemResponse dto = new CartItemResponse(
                item.getCartItemId(),
                item.getProduct().getProductId(),
                item.getProduct().getProductName(),
                item.getProduct().getBrand(),
                item.getProduct().getPrice(),
                item.getQuantity()
        );

        response.add(dto);
    }

    return response;
}


public String updateCartQuantity(String email, int cartItemId, int quantity) {

    if (quantity <= 0) {
        throw new RuntimeException("Quantity must be greater than zero");
    }

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new RuntimeException("Cart item not found"));

    if (!cartItem.getCart().getUser().getEmail().equals(email)) {
        throw new RuntimeException("You are not allowed to update this cart item");
    }

    cartItem.setQuantity(quantity);

    cartItemRepository.save(cartItem);

    return "Cart quantity updated successfully";
}


public String removeCartItem(String email, int cartItemId) {

    CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new RuntimeException("Cart item not found"));

    if (!cartItem.getCart().getUser().getEmail().equals(email)) {
        throw new RuntimeException("You are not allowed to remove this cart item");
    }

    cartItemRepository.delete(cartItem);

    return "Cart item removed successfully";
}


public String clearCart(String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    Optional<Cart> optionalCart = cartRepository.findByUser(user);

    // If the customer has no backend cart, nothing needs clearing
    if (optionalCart.isEmpty()) {
        return "Cart is already empty";
    }

    Cart cart = optionalCart.get();

    List<CartItem> cartItems =
            cartItemRepository.findByCartCartId(cart.getCartId());

    cartItemRepository.deleteAll(cartItems);

    return "Cart cleared successfully";
}


}
