package com.example.paymentservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class PaymentStatusController {

    private final String release;

    PaymentStatusController(@Value("${payment.service.release}") String release) {
        this.release = release;
    }

    @GetMapping("/api/payments/status")
    PaymentStatus status() {
        return new PaymentStatus("payment-service", release);
    }

    record PaymentStatus(String service, String release) {}
}
