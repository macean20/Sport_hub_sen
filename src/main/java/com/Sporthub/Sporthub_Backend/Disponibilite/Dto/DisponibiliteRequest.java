package com.Sporthub.Sporthub_Backend.Disponibilite.Dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder

public record DisponibiliteRequest(

        @NotNull
        String jourSemaine,

        @NotNull
        LocalDate dateDebut,

        @NotNull
        LocalDate dateFin,

        @NotNull
        LocalTime heureDebut,

        @NotNull
        LocalTime heureFin,

        @NotNull
        Long terrainId



) {
}