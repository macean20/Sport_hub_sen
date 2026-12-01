package com.Sporthub.Sporthub_Backend.User.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;
import com.Sporthub.Sporthub_Backend.User.Dto.CoachResponse;
import com.Sporthub.Sporthub_Backend.User.Dto.CoachUpdateRequest;
import com.Sporthub.Sporthub_Backend.User.Service.CoachService;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/coachs")
@Validated
@RequiredArgsConstructor
public class CoachController {

    private final CoachService coachService;

    // ───────────────── TOUS LES COACHS ─────────────────

    @GetMapping
    public ResponseEntity<PageResponse<CoachResponse>> getAllCoachs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nom
    ) {
        return ResponseEntity.ok(
                coachService.getAllCoachs(page, size, nom)
        );
    }

    // ───────────────── COACH PAR ID ─────────────────

    @GetMapping("/{id}")
    public ResponseEntity<CoachResponse> getCoachById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                coachService.getCoachById(id)
        );
    }

    // ───────────────── MON PROFIL ─────────────────

    @GetMapping("/me")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<CoachResponse> monProfil() {
        return ResponseEntity.ok(
                coachService.monProfil()
        );
    }

    // ───────────────── MODIFIER MON PROFIL ─────────────────

    @PutMapping("/me")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<CoachResponse> modifierMonProfil(
            @RequestBody CoachUpdateRequest request
    ) {
        return ResponseEntity.ok(
                coachService.modifierMonProfil(request)
        );
    }

    // ───────────────── PROXIMITE ─────────────────

    @GetMapping("/nearby")
    public ResponseEntity<List<CoachResponse>> getByProximite(
            @RequestParam
            @DecimalMin(value = "-90.0",  message = "Latitude invalide (min -90)")
            @DecimalMax(value = "90.0",   message = "Latitude invalide (max 90)")
            double lat,

            @RequestParam
            @DecimalMin(value = "-180.0", message = "Longitude invalide (min -180)")
            @DecimalMax(value = "180.0",  message = "Longitude invalide (max 180)")
            double lng,

            @RequestParam(defaultValue = "5.0")
            @Positive(message = "Le rayon doit être positif")
            @Max(value = 50, message = "Le rayon ne peut pas dépasser 50 km")
            double rayon
    ) {
        return ResponseEntity.ok(
                coachService.getCoachsByProximite(lat, lng, rayon)
        );
    }
}
