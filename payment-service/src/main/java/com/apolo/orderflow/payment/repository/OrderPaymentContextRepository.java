package com.apolo.orderflow.payment.repository;

import com.apolo.orderflow.payment.entity.OrderPaymentContext;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderPaymentContextRepository extends JpaRepository<OrderPaymentContext, UUID> {
}
