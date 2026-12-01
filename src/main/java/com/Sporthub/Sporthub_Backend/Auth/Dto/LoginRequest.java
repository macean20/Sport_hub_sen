package com.Sporthub.Sporthub_Backend.Auth.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Email
        String email,

        @NotBlank
        String motDePasse
) {
} 
