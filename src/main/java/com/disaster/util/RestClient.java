package com.disaster.util;

import com.disaster.dto.AuthDtos;
import com.disaster.dto.DisasterDtos;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * HTTP JSON client for JavaFX UI → Spring Boot servlets.
 */
public class RestClient {

    private static final String BASE = "http://localhost:8081";
    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public RestClient(ObjectMapper mapper) {
        this.mapper = mapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public RestClient() {
        this(new ObjectMapper());
    }

    public AuthDtos.AuthResponse postLogin(String username, String password) throws Exception {
        AuthDtos.LoginRequest req = new AuthDtos.LoginRequest();
        req.username = username;
        req.password = password;
        String json = mapper.writeValueAsString(req);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/auth/login"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), AuthDtos.AuthResponse.class);
    }

    public AuthDtos.AuthResponse postRegister(String username, String password, String confirm) throws Exception {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest();
        req.username = username;
        req.password = password;
        req.confirmPassword = confirm;
        String json = mapper.writeValueAsString(req);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/auth/register"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), AuthDtos.AuthResponse.class);
    }

    public DisasterDtos.PredictResponse postPredict(DisasterDtos.PredictRequest req) throws Exception {
        String json = mapper.writeValueAsString(req);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/disaster/predict"))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), DisasterDtos.PredictResponse.class);
    }

    public DisasterDtos.HistoryResponse getHistory() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/disaster/history"))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), DisasterDtos.HistoryResponse.class);
    }

    public DisasterDtos.AlertsResponse getAlerts() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/disaster/alerts"))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), DisasterDtos.AlertsResponse.class);
    }

    public DisasterDtos.SolutionsResponse getSolutions() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/disaster/solutions"))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), DisasterDtos.SolutionsResponse.class);
    }
}
