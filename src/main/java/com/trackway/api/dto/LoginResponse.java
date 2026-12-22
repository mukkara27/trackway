package com.trackway.api.dto;

public record LoginResponse(
        boolean authenticated,
        String token,
        String username,
        String role,
        String expiresAt) {}