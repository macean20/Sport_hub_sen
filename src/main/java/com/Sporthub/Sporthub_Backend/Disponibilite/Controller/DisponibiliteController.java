package com.Sporthub.Sporthub_Backend.Disponibilite.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteRequest;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteCoachRequest;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteResponse;
import com.Sporthub.Sporthub_Backend.Disponibilite.Services.DisponibiliteService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/disponibilites")
@RequiredArgsConstructor

public class DisponibiliteController {

    private final DisponibiliteService disponibiliteService;

    // ───────────────── AJOUTER DISPONIBILITE ─────────────────

    @PostMapping
    @PreAuthorize(
            "hasAnyRole('GESTIONNAIRE','ADMIN')"
    )

    public ResponseEntity<DisponibiliteResponse>
    ajouterDisponibilite(

            @RequestBody
            DisponibiliteRequest request
    ) {

        return ResponseEntity.ok(

                disponibiliteService
                        .ajouterDisponibilite(
                                request
                        )
        );
    }

    // ───────────────── DISPONIBILITES TERRAIN ─────────────────

    @GetMapping("/terrain/{terrainId}")

    public ResponseEntity<List<DisponibiliteResponse>>
    getDisponibilitesTerrain(

            @PathVariable Long terrainId
    ) {

        return ResponseEntity.ok(

                disponibiliteService
                        .getDisponibilitesTerrain(
                                terrainId
                        )
        );
    }

    // ───────────────── DISPONIBILITES DISPONIBLES ─────────────────

    @GetMapping("/terrain/{terrainId}/disponibles")

    public ResponseEntity<List<DisponibiliteResponse>>
    getDisponibilitesDisponibles(

            @PathVariable Long terrainId
    ) {

        return ResponseEntity.ok(

                disponibiliteService
                        .getDisponibilitesDisponibles(
                                terrainId
                        )
        );
    }

    @GetMapping("/coach/{coachId}")

    public ResponseEntity<List<DisponibiliteResponse>>
    getDisponibilitesCoach(

            @PathVariable Long coachId
    ) {

        return ResponseEntity.ok(

                disponibiliteService
                        .getDisponibilitesCoach(
                                coachId
                        )
        );
    }

    // ───────────────── DISPONIBILITES DU COACH CONNECTE ─────────────────

    @PostMapping("/coach/me")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<DisponibiliteResponse>
    ajouterDisponibiliteCoach(

            @RequestBody
            DisponibiliteCoachRequest request
    ) {

        return ResponseEntity.ok(
                disponibiliteService.ajouterDisponibiliteCoach(request)
        );
    }

    @GetMapping("/coach/me")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<List<DisponibiliteResponse>>
    mesDisponibilitesCoach() {

        return ResponseEntity.ok(
                disponibiliteService.mesDisponibilitesCoach()
        );
    }

    // ───────────────── CHANGER STATUT DISPONIBILITE ─────────────────

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE','ADMIN')")
    public ResponseEntity<DisponibiliteResponse> changerStatut(
            @PathVariable Long id,
            @RequestParam StatutDisponibilite statut
    ) {
        return ResponseEntity.ok(
                disponibiliteService.changerStatut(id, statut)
        );
    }
}
