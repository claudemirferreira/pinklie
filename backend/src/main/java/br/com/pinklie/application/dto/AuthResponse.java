package br.com.pinklie.application.dto;

public record AuthResponse(String token, AuthUserResponse user) {
}
