package com.Sporthub.Sporthub_Backend.SeanceCoach.CONTROLLER;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Dto.SeanceCoachRequest;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Dto.SeanceCoachResponse;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Service.SeanceCoachService;
import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/seances")
@RequiredArgsConstructor

public class SeanceCoachController {

    private final SeanceCoachService seanceCoachService;

    // ───────────────── RESERVER ─────────────────

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<SeanceCoachResponse>
    reserver(

            @RequestBody @Valid
            SeanceCoachRequest request
    ) {

        return ResponseEntity.ok(
                seanceCoachService.reserver(request)
        );
    }

    // ───────────────── MES SEANCES ─────────────────

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<PageResponse<SeanceCoachResponse>>
    mesSeances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        return ResponseEntity.ok(
                seanceCoachService.mesSeances(page, size)
        );
    }

    // ───────────────── SEANCES DU COACH CONNECTE ─────────────────

    @GetMapping("/coach/me")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<PageResponse<SeanceCoachResponse>>
    mesSeancesCoach(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        return ResponseEntity.ok(
                seanceCoachService.mesSeancesCoach(page, size)
        );
    }

    // ───────────────── ACCEPTER / REFUSER ─────────────────

    @GetMapping("/check")
    public ResponseEntity<Boolean> verifierDisponibilite(
            @RequestParam Long coachId,
            @RequestParam LocalDate date,
            @RequestParam LocalTime heureDebut,
            @RequestParam LocalTime heureFin
    ) {

        return ResponseEntity.ok(
                seanceCoachService.verifierDisponibilite(
                        coachId,
                        date,
                        heureDebut,
                        heureFin
                )
        );
    }

    @PutMapping("/{id}/accepter")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<SeanceCoachResponse>
    accepter(

            @PathVariable
            Long id
    ) {

        return ResponseEntity.ok(
                seanceCoachService.accepter(id)
        );
    }

    @PutMapping("/{id}/refuser")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<SeanceCoachResponse>
    refuser(

            @PathVariable
            Long id
    ) {

        return ResponseEntity.ok(
                seanceCoachService.refuser(id)
        );
    }
}
