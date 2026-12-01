package com.Sporthub.Sporthub_Backend.User.Dto;

public record ClientUpdateRequest(

        String nom,

        String prenom,

        String telephone,

        String adresse,

        String ville
) {
}
