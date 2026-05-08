package com.pool.ticket.config;

public record AuthPrincipal(Long userId, String email, String role) {
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
