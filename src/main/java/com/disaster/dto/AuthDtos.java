package com.disaster.dto;
public final class AuthDtos {
    private AuthDtos() {
    }
    public static class LoginRequest {
        public String username;
        public String password;
        public LoginRequest() {
        }
    }
    public static class RegisterRequest {
        public String username;
        public String password;
        public String confirmPassword;
        public RegisterRequest() {
        }
    }
    public static class AuthResponse {
        public boolean success;
        public String message;
        public Integer userId;
        public String username;
        public AuthResponse() {
        }
        public AuthResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static AuthResponse ok(Integer userId, String username) {
            AuthResponse r = new AuthResponse(true, "OK");
            r.userId = userId;
            r.username = username;
            return r;
        }
    }
}



