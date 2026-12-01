package com.Sporthub.Sporthub_Backend.User.Dto;
import lombok.Builder;

@Builder

public record CoachResponse(

        Long id,

        String nom,

        String prenom,

        String email,

        String telephone,

        String description,

        String experience,

        Double tarif,

        String adresseSalle,

        Double latitude,

        Double longitude,

        Double noteMoyenne,

        String imageUrl,

        Double distanceKm

) {
}