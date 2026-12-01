package com.Sporthub.Sporthub_Backend.Reservation.Controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.Sporthub.Sporthub_Backend.Reservation.DTO.ReservationRequest;
import com.Sporthub.Sporthub_Backend.Reservation.DTO.ReservationResponse;
import com.Sporthub.Sporthub_Backend.Reservation.Service.ReservationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor

public class ReservationController {

    private final ReservationService reservationService;

    // ───────────────── RESERVER ─────────────────

    @PostMapping

    @PreAuthorize("hasRole('CLIENT')")

    public ResponseEntity<ReservationResponse> reserver(

            @RequestBody @Valid
            ReservationRequest request
    ) {

        return ResponseEntity.ok(
                reservationService.reserver(request)
        );
    }

    // ───────────────── MES RESERVATIONS ─────────────────

    @GetMapping("/me")

    @PreAuthorize("hasRole('CLIENT')")

    public ResponseEntity<List<ReservationResponse>>
    mesReservations() {

        return ResponseEntity.ok(
                reservationService.mesReservations()
        );
    }

    // ───────────────── ACCEPTER / REFUSER RESERVATION ─────────────────

    @PutMapping("/{id}/accepter")
    @PreAuthorize("hasRole('GESTIONNAIRE')")
    public ResponseEntity<ReservationResponse>
    accepter(

            @PathVariable
            Long id
    ) {

        return ResponseEntity.ok(
                reservationService.accepter(id)
        );
    }

    @PutMapping("/{id}/refuser")
    @PreAuthorize("hasRole('GESTIONNAIRE')")
    public ResponseEntity<ReservationResponse>
    refuser(

            @PathVariable
            Long id
    ) {

        return ResponseEntity.ok(
                reservationService.refuser(id)
        );
    }


    // ───────────────── VERIFIER DISPONIBILITE ─────────────────

@GetMapping("/check")

public ResponseEntity<Boolean> verifierDisponibilite(

        @RequestParam Long terrainId,

        @RequestParam LocalDate date,

        @RequestParam LocalTime heureDebut,

        @RequestParam LocalTime heureFin
) {

    return ResponseEntity.ok(

            reservationService.verifierDisponibilite(
                    terrainId,
                    date,
                    heureDebut,
                    heureFin
            )
    );
}
}
