package com.Sporthub.Sporthub_Backend.Reservation.DTO;
import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;

import lombok.Builder;

@Builder

public record ReservationResponse(

        Long id,

        LocalDate dateReservation,

        LocalTime heureDebut,

        LocalTime heureFin,

        Double montantTotal,

        StatutReservation statut,

        // CLIENT

        Long clientId,

        String nomClient,

        // TERRAIN

        Long terrainId,

        String nomTerrain,

        String localisationTerrain,

        Boolean paiementEffectue

) {
}