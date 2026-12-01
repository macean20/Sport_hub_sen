package com.Sporthub.Sporthub_Backend.Reservation.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record ReservationRequest(

        @NotNull(message = "L'identifiant du terrain est obligatoire")
        Long terrainId,

        @NotNull(message = "La date de réservation est obligatoire")
        LocalDate dateReservation,

        @NotNull(message = "L'heure de début est obligatoire")
        LocalTime heureDebut,

        @NotNull(message = "L'heure de fin est obligatoire")
        LocalTime heureFin

) {
}