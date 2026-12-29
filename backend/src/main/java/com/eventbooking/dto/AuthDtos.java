package com.eventbooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record RegisterRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @Size(min = 6) String password
    ) {
        public RegisterRequest {
            email = email == null ? null : email.trim();
        }
    }
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
        public LoginRequest {
            email = email == null ? null : email.trim();
        }
    }
    public record AuthResponse(String token, Long id, String name, String email, String role) {}
}
