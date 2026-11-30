
package com.shopkart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopkart.entity.Order;
import com.shopkart.entity.User;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    List<Order> findByUser(User user);

    List<Order> findAllByOrderByOrderDateDesc();
}