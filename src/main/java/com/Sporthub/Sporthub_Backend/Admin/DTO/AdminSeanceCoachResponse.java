package com.Sporthub.Sporthub_Backend.Admin.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;

import lombok.Builder;

@Builder
public record AdminSeanceCoachResponse(

        Long id,

        LocalDate dateSeance,

        LocalTime heureDebut,

        LocalTime heureFin,

        Double montant,

        StatutSeance statut,

        Boolean paiementEffectue,

        Long clientId,

        String clientNom,

        String clientEmail,

        Long coachId,

        String coachNom,

        String coachEmail
) {
}
