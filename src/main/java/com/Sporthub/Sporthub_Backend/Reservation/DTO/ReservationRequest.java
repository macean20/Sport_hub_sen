package com.Sporthub.Sporthub_Backend.Reservation.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(

        Long terrainId,

        LocalDate dateReservation,

        LocalTime heureDebut,

        LocalTime heureFin

) {
}