package com.pool.auth.dto;

public record AuthResponse(String token, Long userId, String email, String role) {
}
