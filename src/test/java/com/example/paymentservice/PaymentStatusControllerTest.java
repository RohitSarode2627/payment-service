package com.example.paymentservice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentStatusControllerTest {

    @Test
    void reportsTheConfiguredRelease() {
        var controller = new PaymentStatusController("v2");

        assertEquals(new PaymentStatusController.PaymentStatus("payment-service", "v2"), controller.status());
    }
}
