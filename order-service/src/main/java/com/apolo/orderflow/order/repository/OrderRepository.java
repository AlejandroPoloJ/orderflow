package com.apolo.orderflow.order.repository;

import com.apolo.orderflow.order.entity.Order;
import com.apolo.orderflow.order.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByCustomerId(String customerId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCustomerIdAndStatus(
            String customerId,
            OrderStatus status
    );
}