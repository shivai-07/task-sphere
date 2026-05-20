package com.shashank.example.tasksphere.apigateway;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiGatewayApplicationTests {

    private static HttpServer userBackend;
    private static HttpServer taskBackend;

    @LocalServerPort
    private int port;

    @BeforeAll
    static void startBackends() throws IOException {
        userBackend = createBackendServer("/auth/ping", "{\"service\":\"users-service\"}");
        taskBackend = createBackendServer("/api/tasks/ping", "{\"service\":\"task-service\"}");
    }

    @AfterAll
    static void stopBackends() {
        if (userBackend != null) {
            userBackend.stop(0);
        }
        if (taskBackend != null) {
            taskBackend.stop(0);
        }
    }

    @DynamicPropertySource
    static void registerGatewayRoutes(DynamicPropertyRegistry registry) throws IOException {
        if (userBackend == null || taskBackend == null) {
            startBackends();
        }
        registry.add("spring.cloud.gateway.routes[0].uri", () -> "http://localhost:" + userBackend.getAddress().getPort());
        registry.add("spring.cloud.gateway.routes[1].uri", () -> "http://localhost:" + taskBackend.getAddress().getPort());
    }

    @Test
    void contextLoads() {
    }

    @Test
    void shouldForwardAuthRouteToUserService() throws IOException, InterruptedException {
        HttpResponse<String> response = sendGet("/auth/ping");

        assertEquals(200, response.statusCode());
        assertEquals("{\"service\":\"users-service\"}", response.body());
    }

    @Test
    void shouldForwardTaskRouteToTaskService() throws IOException, InterruptedException {
        HttpResponse<String> response = sendGet("/api/tasks/ping");

        assertEquals(200, response.statusCode());
        assertEquals("{\"service\":\"task-service\"}", response.body());
    }

    private static HttpServer createBackendServer(String path, String responseBody) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext(path, exchange -> writeJsonResponse(exchange, responseBody));
        server.start();
        return server;
    }

    private static void writeJsonResponse(HttpExchange exchange, String responseBody) throws IOException {
        byte[] payload = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, payload.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(payload);
        }
    }

    private HttpResponse<String> sendGet(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET()
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
