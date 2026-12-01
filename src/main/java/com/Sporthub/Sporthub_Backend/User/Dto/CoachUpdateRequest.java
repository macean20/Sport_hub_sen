package com.Sporthub.Sporthub_Backend.User.Dto;

public record CoachUpdateRequest(

        String description,

        String experience,

        Double tarif,

        String adresseSalle,

        String imageUrl
) {
}
