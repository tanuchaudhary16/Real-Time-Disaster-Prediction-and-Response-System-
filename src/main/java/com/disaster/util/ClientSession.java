package com.disaster.util;

/**
 * Client-side session after successful login (JavaFX app).
 */
public final class ClientSession {

    private static Integer userId;
    private static String username;

    private ClientSession() {
    }

    public static void login(Integer id, String name) {
        userId = id;
        username = name;
    }

    public static void logout() {
        userId = null;
        username = null;
    }

    public static boolean isLoggedIn() {
        return userId != null;
    }

    public static Integer getUserId() {
        return userId;
    }

    public static String getUsername() {
        return username;
    }
}
