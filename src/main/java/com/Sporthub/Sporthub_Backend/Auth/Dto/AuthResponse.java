package com.Sporthub.Sporthub_Backend.Auth.Dto;

import lombok.Builder;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;

@Builder
public record AuthResponse(
        String token,
        Long userId,
        String nom,
        String prenom,
        String email,
        Role role
) {
}