package com.Sporthub.Sporthub_Backend.User.Dto;

import lombok.Builder;

@Builder
public record ClientResponse(

        Long id,

        String nom,

        String prenom,

        String email,

        String telephone,

        String adresse,

        String ville
) {
}
