package com.Sporthub.Sporthub_Backend.SeanceCoach.Dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record SeanceCoachRequest(

        @NotNull(message = "L'identifiant du coach est obligatoire")
        Long coachId,

        @NotNull(message = "La date de séance est obligatoire")
        LocalDate dateSeance,

        @NotNull(message = "L'heure de début est obligatoire")
        LocalTime heureDebut,

        @NotNull(message = "L'heure de fin est obligatoire")
        LocalTime heureFin

) {
}