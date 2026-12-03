package com.bookflow.gateway;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiGatewayRoutingTest {

    private static HttpServer organization;
    private static HttpServer booking;

    @LocalServerPort
    private int gatewayPort;

    @DynamicPropertySource
    static void configureUpstreams(DynamicPropertyRegistry registry) throws IOException {
        organization = startStub("organization");
        booking = startStub("booking");

        registry.add("BOOKFLOW_ORGANIZATION_URI", () -> "http://127.0.0.1:" + organization.getAddress().getPort());
        registry.add("BOOKFLOW_BOOKING_URI", () -> "http://127.0.0.1:" + booking.getAddress().getPort());
    }

    @AfterAll
    static void stopUpstreams() {
        if (organization != null) {
            organization.stop(0);
        }
        if (booking != null) {
            booking.stop(0);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "/api/organizations, organization",
            "/api/organizations/abc?include=members, organization",
            "/api/bookings, booking",
            "/api/bookings/xyz?include=details, booking"
    })
    void forwardsPathAndQueryToMatchingService(String path, String service) throws IOException, InterruptedException {
        HttpResponse<String> response = get(path);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo(service + " " + path);
    }

    @Test
    void returnsNotFoundForUnmatchedPath() throws IOException, InterruptedException {
        assertThat(get("/api/unknown").statusCode()).isEqualTo(404);
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + gatewayPort + path))
                .timeout(Duration.ofSeconds(5))
                .build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    private static HttpServer startStub(String service) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                byte[] response = (service + " " + exchange.getRequestURI()).getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            }
        });
        server.start();
        return server;
    }
}
