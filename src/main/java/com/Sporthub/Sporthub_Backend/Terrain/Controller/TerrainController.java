package com.Sporthub.Sporthub_Backend.Terrain.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;

import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainRequest;
import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainResponse;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.Terrain.Service.TerrainService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/terrains")
@Validated
@RequiredArgsConstructor

public class TerrainController {

    private final TerrainService terrainService;

    // ───────────────── CREATE ─────────────────

    @PostMapping
    public ResponseEntity<TerrainResponse> createTerrain(
            @Valid @RequestBody TerrainRequest request
    ) {

        return ResponseEntity.ok(
                terrainService.createTerrain(request)
        );
    }

    // ───────────────── GET ALL (paginé) ─────────────────

    @GetMapping
    public ResponseEntity<PageResponse<TerrainResponse>> getAllTerrains(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        return ResponseEntity.ok(
                terrainService.getAllTerrains(page, size)
        );
    }

    // ───────────────── GET BY ID ─────────────────

    @GetMapping("/{id}")
    public ResponseEntity<TerrainResponse> getTerrainById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                terrainService.getTerrainById(id)
        );
    }

    // ───────────────── UPDATE ─────────────────

@PutMapping("/{id}")
public ResponseEntity<TerrainResponse> updateTerrain(

        @PathVariable Long id,

        @Valid @RequestBody
        TerrainRequest request
) {

    return ResponseEntity.ok(

            terrainService.updateTerrain(
                    id,
                    request
            )
    );
}

    // ───────────────── DELETE ─────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTerrain(
            @PathVariable Long id
    ) {

        terrainService.deleteTerrain(id);

        return ResponseEntity.noContent().build();
    }

    // ───────────────── FILTER LOCALISATION ─────────────────

@GetMapping("/localisation")
public ResponseEntity<List<TerrainResponse>>
getByLocalisation(

        @RequestParam String ville
) {

    return ResponseEntity.ok(

            terrainService
                    .getTerrainsByLocalisation(
                            ville
                    )
    );

}


// ───────────────── FILTER TYPE ─────────────────

@GetMapping("/type")
public ResponseEntity<List<TerrainResponse>>
getByType(

        @RequestParam TypeTerrain type
) {

    return ResponseEntity.ok(

            terrainService.getTerrainsByType(
                    type
            )
    );
}

    // ───────────────── FILTER PRIX ─────────────────
@GetMapping("/prix")
public ResponseEntity<List<TerrainResponse>>
getByPrix(

        @RequestParam Double prix
) {

    return ResponseEntity.ok(

            terrainService.getTerrainsByPrix(
                    prix
            )
    );
}

    // ───────────────── PROXIMITE ─────────────────

    @GetMapping("/nearby")
    public ResponseEntity<List<TerrainResponse>> getByProximite(
            @RequestParam
            @DecimalMin(value = "-90.0", message = "Latitude invalide (min -90)")
            @DecimalMax(value = "90.0",  message = "Latitude invalide (max 90)")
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
                terrainService.getTerrainsByProximite(lat, lng, rayon)
        );
    }
}