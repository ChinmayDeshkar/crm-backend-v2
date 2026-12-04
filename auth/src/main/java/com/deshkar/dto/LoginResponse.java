package com.deshkar.dto;

public record LoginResponse (
        int status,
        String token,
        String message,
        String action
)
{}
