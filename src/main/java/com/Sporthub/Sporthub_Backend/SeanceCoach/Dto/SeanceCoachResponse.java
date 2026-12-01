package com.Sporthub.Sporthub_Backend.SeanceCoach.Dto;
import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;

import lombok.Builder;

@Builder

public record SeanceCoachResponse(

        Long id,

        LocalDate dateSeance,

        LocalTime heureDebut,

        LocalTime heureFin,

        Double montant,

        StatutSeance statut,

        // CLIENT

        Long clientId,

        String nomClient,

        // COACH

        Long coachId,

        String nomCoach,

        Boolean paiementEffectue

) {
}