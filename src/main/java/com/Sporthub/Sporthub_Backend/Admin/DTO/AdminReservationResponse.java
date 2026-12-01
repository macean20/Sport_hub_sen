package com.Sporthub.Sporthub_Backend.Admin.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;

import lombok.Builder;

@Builder
public record AdminReservationResponse(

        Long id,

        LocalDate dateReservation,

        LocalTime heureDebut,

        LocalTime heureFin,

        Double montantTotal,

        StatutReservation statut,

        Boolean paiementEffectue,

        Long clientId,

        String clientNom,

        String clientEmail,

        Long terrainId,

        String terrainNom,

        String terrainLocalisation,

        Long gestionnaireId,

        String gestionnaireNom,

        String gestionnaireEmail
) {
}
