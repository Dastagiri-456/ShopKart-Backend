
package com.shopkart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopkart.entity.CartItem;
import com.shopkart.entity.Cart;
import com.shopkart.entity.Product;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {

    List<CartItem> findByCartCartId(int cartId);

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

}
