package com.Sporthub.Sporthub_Backend.User.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteRequest;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteResponse;
import com.Sporthub.Sporthub_Backend.Disponibilite.Services.DisponibiliteService;

import com.Sporthub.Sporthub_Backend.Reservation.DTO.ReservationResponse;
import com.Sporthub.Sporthub_Backend.Reservation.Service.ReservationService;

import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainRequest;
import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainResponse;
import com.Sporthub.Sporthub_Backend.Terrain.Service.TerrainService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/gestionnaire")
@RequiredArgsConstructor
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class GestionTerrainController {

    private final TerrainService terrainService;

    private final DisponibiliteService disponibiliteService;

    private final ReservationService reservationService;

    // ───────────────── TERRAINS ─────────────────

    @PostMapping("/terrains")
    public ResponseEntity<TerrainResponse> createTerrain(
            @RequestBody @Valid TerrainRequest request
    ) {

        return ResponseEntity.ok(
                terrainService.createTerrain(request)
        );
    }

    @GetMapping("/terrains")
    public ResponseEntity<List<TerrainResponse>> getMyTerrains() {

        return ResponseEntity.ok(
                terrainService.getMyTerrains()
        );
    }

    @GetMapping("/terrains/{id}")
    public ResponseEntity<TerrainResponse> getTerrainById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                terrainService.getTerrainById(id)
        );
    }

    @PutMapping("/terrains/{id}")
    public ResponseEntity<TerrainResponse> updateTerrain(
            @PathVariable Long id,
            @RequestBody @Valid TerrainRequest request
    ) {

        return ResponseEntity.ok(
                terrainService.updateTerrain(id, request)
        );
    }

    @DeleteMapping("/terrains/{id}")
    public ResponseEntity<Void> deleteTerrain(
            @PathVariable Long id
    ) {

        terrainService.deleteTerrain(id);

        return ResponseEntity.noContent().build();
    }

    // ───────────────── DISPONIBILITES ─────────────────

    @PostMapping("/disponibilites")
    public ResponseEntity<DisponibiliteResponse> ajouterDisponibilite(
            @RequestBody @Valid DisponibiliteRequest request
    ) {

        return ResponseEntity.ok(
                disponibiliteService.ajouterDisponibilite(request)
        );
    }

    @GetMapping("/terrains/{terrainId}/disponibilites")
    public ResponseEntity<List<DisponibiliteResponse>>
    getDisponibilitesTerrain(
            @PathVariable Long terrainId
    ) {

        return ResponseEntity.ok(
                disponibiliteService
                        .getDisponibilitesTerrain(terrainId)
        );
    }

    @GetMapping("/terrains/{terrainId}/disponibles")
    public ResponseEntity<List<DisponibiliteResponse>>
    getDisponibilitesDisponibles(
            @PathVariable Long terrainId
    ) {

        return ResponseEntity.ok(
                disponibiliteService
                        .getDisponibilitesDisponibles(terrainId)
        );
    }

    // ───────────────── RESERVATIONS ─────────────────

    @PutMapping("/reservations/{reservationId}/accepter")
    public ResponseEntity<ReservationResponse>
    accepterReservation(
            @PathVariable Long reservationId
    ) {

        return ResponseEntity.ok(
                reservationService.accepter(reservationId)
        );
    }

    @PutMapping("/reservations/{reservationId}/refuser")
    public ResponseEntity<ReservationResponse>
    refuserReservation(
            @PathVariable Long reservationId
    ) {

        return ResponseEntity.ok(
                reservationService.refuser(reservationId)
        );
    }
    @GetMapping("/reservations")
public ResponseEntity<List<ReservationResponse>>
getReservationsGestionnaire() {

    return ResponseEntity.ok(
            reservationService
                    .getReservationsGestionnaire()
    );
}


}