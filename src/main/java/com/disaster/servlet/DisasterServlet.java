package com.disaster.servlet;

import com.disaster.dto.DisasterDtos;
import com.disaster.service.DisasterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP Servlet for disaster prediction and related data.
 * Mapped under /api/disaster/* — paths: /predict, /history, /alerts, /solutions
 */
public class DisasterServlet extends HttpServlet {

    private final DisasterService disasterService;
    private final ObjectMapper objectMapper;

    public DisasterServlet(DisasterService disasterService, ObjectMapper objectMapper) {
        this.disasterService = disasterService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json");
        String path = req.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if ("/predict".equals(path)) {
                DisasterDtos.PredictRequest body = objectMapper.readValue(req.getInputStream(), DisasterDtos.PredictRequest.class);
                DisasterDtos.PredictResponse result = disasterService.predict(body);
                objectMapper.writeValue(resp.getWriter(), result);
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            objectMapper.writeValue(resp.getWriter(), error("Unknown POST path"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(resp.getWriter(), error(e.getMessage()));
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json");
        String path = req.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if ("/history".equals(path)) {
                objectMapper.writeValue(resp.getWriter(), disasterService.history());
                return;
            }
            if ("/alerts".equals(path)) {
                objectMapper.writeValue(resp.getWriter(), disasterService.liveAlerts());
                return;
            }
            if ("/solutions".equals(path)) {
                objectMapper.writeValue(resp.getWriter(), disasterService.solutions());
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            objectMapper.writeValue(resp.getWriter(), error("Unknown GET path"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(resp.getWriter(), error(e.getMessage()));
        }
    }

    private static java.util.Map<String, Object> error(String msg) {
        return java.util.Map.of(
                "success", Boolean.FALSE,
                "message", msg != null ? msg : "error");
    }
}
