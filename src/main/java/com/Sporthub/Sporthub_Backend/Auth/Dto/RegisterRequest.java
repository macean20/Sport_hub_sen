package com.Sporthub.Sporthub_Backend.Auth.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;


public record RegisterRequest(
        @NotBlank
        String nom,

        @NotBlank
        String prenom,

        @Email
        String email,

        @NotBlank
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
        String motDePasse,

        String telephone,

        Role role,


        String adresse,

        String ville,


        String description,

        String experience,

        Double tarif,

        String adresseSalle,

        String imageUrl,

        String matricule
 ) {
}