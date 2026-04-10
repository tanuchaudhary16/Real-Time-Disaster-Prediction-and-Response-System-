package com.disaster.servlet;

import com.disaster.dto.AuthDtos;
import com.disaster.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP Servlet for authentication (login / register).
 * Mapped under /api/auth/* — use path: /login, /register
 */
public class AuthServlet extends HttpServlet {

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public AuthServlet(AuthService authService, ObjectMapper objectMapper) {
        this.authService = authService;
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
            if ("/login".equals(path)) {
                AuthDtos.LoginRequest body = objectMapper.readValue(req.getInputStream(), AuthDtos.LoginRequest.class);
                AuthDtos.AuthResponse result = authService.login(body.username, body.password);
                objectMapper.writeValue(resp.getWriter(), result);
                return;
            }
            if ("/register".equals(path)) {
                AuthDtos.RegisterRequest body = objectMapper.readValue(req.getInputStream(), AuthDtos.RegisterRequest.class);
                AuthDtos.AuthResponse result = authService.register(body.username, body.password, body.confirmPassword);
                objectMapper.writeValue(resp.getWriter(), result);
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            objectMapper.writeValue(resp.getWriter(), new AuthDtos.AuthResponse(false, "Unknown path"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(resp.getWriter(), new AuthDtos.AuthResponse(false, e.getMessage()));
        }
    }
}
