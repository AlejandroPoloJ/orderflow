package com.apolo.orderflow.payment.controller;

import com.apolo.orderflow.payment.dto.response.PaymentResponse;
import com.apolo.orderflow.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<List<PaymentResponse>> getByOrderId(
            @PathVariable UUID orderId
    ) {
        return ResponseEntity.ok(
                paymentService.getByOrderId(orderId)
        );
    }
}
