package com.Sporthub.Sporthub_Backend.Admin.DTO;

import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;

import lombok.Builder;

@Builder
public record AdminUserResponse(

        Long id,

        String nom,

        String prenom,

        String email,

        String telephone,

        Role role,

        Boolean actif
) {
}
