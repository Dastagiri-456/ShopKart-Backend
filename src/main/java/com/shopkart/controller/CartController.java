
package com.shopkart.controller;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.security.Principal;

import com.shopkart.dto.CartItemResponse;
import com.shopkart.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Add product to cart
    @PostMapping("/add")
    public String addToCart(
            Principal principal,
            @RequestParam int productId,
            @RequestParam int quantity) {

        String email = principal.getName();
        return cartService.addToCart(email, productId, quantity);
    }

    // View cart
    @GetMapping("/view")
    public List<CartItemResponse> viewCart(Principal principal) {

        String email = principal.getName();
        return cartService.getCartItems(email);
    }

    // Update cart quantity
    @PutMapping("/update")
    public String updateCartQuantity(
            Principal principal,
            @RequestParam int cartItemId,
            @RequestParam int quantity) {

        String email = principal.getName();
        return cartService.updateCartQuantity(email, cartItemId, quantity);
    }

    // Remove cart item
    @DeleteMapping("/remove")
    public String removeCartItem(
            Principal principal,
            @RequestParam int cartItemId) {

        String email = principal.getName();
        return cartService.removeCartItem(email, cartItemId);
    }

    // Clear entire cart
    @DeleteMapping("/clear")
    public String clearCart(Principal principal) {

        String email = principal.getName();
        return cartService.clearCart(email);
    }
}
