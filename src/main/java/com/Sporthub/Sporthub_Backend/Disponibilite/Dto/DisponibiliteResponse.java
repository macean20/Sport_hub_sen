package com.Sporthub.Sporthub_Backend.Disponibilite.Dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;

import lombok.Builder;

@Builder

public record DisponibiliteResponse(

        Long id,

        String jourSemaine,

        LocalDate dateDebut,

        LocalDate dateFin,

        LocalTime heureDebut,

        LocalTime heureFin,

        StatutDisponibilite statut,

        Long terrainId,

        String nomTerrain,

        Long coachId,

        String nomCoach


        

) {
}