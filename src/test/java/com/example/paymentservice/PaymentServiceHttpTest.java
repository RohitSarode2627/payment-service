package com.example.paymentservice;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        useMainMethod = SpringBootTest.UseMainMethod.ALWAYS,
        properties = "payment.service.release=test-release"
)
class PaymentServiceHttpTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Test
    void returnsTheReleaseOverHttp() throws IOException, InterruptedException, JSONException {
        JSONAssert.assertEquals("""
                {"service":"payment-service","release":"test-release"}
                """, get("/api/payments/status"), true);
    }

    @Test
    void reportsReadyAndLive() throws IOException, InterruptedException, JSONException {
        JSONAssert.assertEquals("""
                {"status":"UP"}
                """, get("/actuator/health/readiness"), false);
        JSONAssert.assertEquals("""
                {"status":"UP"}
                """, get("/actuator/health/liveness"), false);
    }

    @Test
    void exposesRequestLatencyBucketsForPrometheus() throws IOException, InterruptedException {
        get("/api/payments/status");
        var metrics = get("/actuator/prometheus");

        assertTrue(metrics.lines().anyMatch(line ->
                        line.startsWith("http_server_requests_seconds_bucket{")
                                && line.contains("uri=\"/api/payments/status\"")),
                "Expected Prometheus histogram buckets for the payment status route");
    }

    private String get(String path) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(10))
                .build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), path);
        return response.body();
    }
}
