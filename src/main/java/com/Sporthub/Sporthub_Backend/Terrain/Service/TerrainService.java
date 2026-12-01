package com.Sporthub.Sporthub_Backend.Terrain.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.Sporthub.Sporthub_Backend.Shared.Util.GeoUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityNotFoundException;
import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;

import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;

import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainRequest;
import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainResponse;

import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;

import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;

import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class TerrainService {

    private static final Logger log = LoggerFactory.getLogger(TerrainService.class);

    private final TerrainRepository terrainRepository;

    private final GestionnaireTerrainRepository
            gestionnaireRepository;

    // ───────────────── CREATE ─────────────────

    public TerrainResponse createTerrain(
            TerrainRequest request
    ) {

        GestionnaireTerrain gestionnaire =
                getCurrentGestionnaire();

        Terrain terrain = Terrain.builder()

                .nom(
                        request.getNom()
                )

                .localisation(
                        request.getLocalisation()
                )

                .latitude(request.getLatitude())

                .longitude(request.getLongitude())

                .type(
                        request.getType()
                )

                .prixHeure(
                        request.getPrixHeure()
                )

                .description(
                        request.getDescription()
                )

                .imageUrl(
                        request.getImageUrl()
                )

                .noteMoyenne(
                        request.getNoteMoyenne()
                )

                .gestionnaire(
                        gestionnaire
                )

                .build();

        terrainRepository.save(
                terrain
        );

        return mapToResponse(
                terrain
        );
    }

    // ───────────────── GET ALL ─────────────────

    public PageResponse<TerrainResponse>
    getAllTerrains(
            int page,
            int size
    ) {

        Pageable pageable =
                PageRequest.of(page, size);

        return PageResponse.fromPage(

                terrainRepository
                        .findAll(pageable)

                        .map(this::mapToResponse)
        );
    }

    // ───────────────── GET BY ID ─────────────────

    public TerrainResponse getTerrainById(
            Long id
    ) {

        Terrain terrain =

                terrainRepository
                        .findById(id)

                        .orElseThrow(() ->

                                new EntityNotFoundException(
                                        "Terrain introuvable avec id: " + id
                                )
                        );

        return mapToResponse(
                terrain
        );
    }

    // ───────────────── UPDATE ─────────────────

    public TerrainResponse updateTerrain(

            Long id,

            TerrainRequest request
    ) {

        Terrain terrain =

                terrainRepository
                        .findById(id)

                        .orElseThrow(() ->

                                new EntityNotFoundException(
                                        "Terrain introuvable avec id: " + id
                                )
                        );

        terrain.setNom(
                request.getNom()
        );

        terrain.setLocalisation(
                request.getLocalisation()
        );

        terrain.setLatitude(request.getLatitude());

        terrain.setLongitude(request.getLongitude());

        terrain.setType(
                request.getType()
        );

        terrain.setPrixHeure(
                request.getPrixHeure()
        );

        terrain.setDescription(
                request.getDescription()
        );

        terrain.setImageUrl(
                request.getImageUrl()
        );

        terrain.setNoteMoyenne(
                request.getNoteMoyenne()
        );

        terrainRepository.save(
                terrain
        );

        return mapToResponse(
                terrain
        );
    }

    // ───────────────── DELETE ─────────────────

    public void deleteTerrain(
            Long id
    ) {

        Terrain terrain =

                terrainRepository
                        .findById(id)

                        .orElseThrow(() ->

                                new EntityNotFoundException(
                                        "Terrain introuvable avec id: " + id
                                )
                        );

        terrainRepository.delete(
                terrain
        );
    }

    // ───────────────── FILTER LOCALISATION ─────────────────

    public List<TerrainResponse>
    getTerrainsByLocalisation(
            String ville
    ) {

        return terrainRepository

                .findByLocalisationContainingIgnoreCase(ville)

                .stream()

                .map(this::mapToResponse)

                .collect(Collectors.toList());
    }

    // ───────────────── FILTER TYPE ─────────────────

    public List<TerrainResponse>
    getTerrainsByType(
            TypeTerrain type
    ) {

        return terrainRepository

                .findByType(type)

                .stream()

                .map(this::mapToResponse)

                .collect(Collectors.toList());
    }

    // ───────────────── PROXIMITE ─────────────────

    public List<TerrainResponse> getTerrainsByProximite(
            double lat, double lng, double rayonKm
    ) {
        return terrainRepository.findAll()
                .stream()
                .filter(t -> t.getLatitude() != null && t.getLongitude() != null)
                .map(t -> {
                    double dist = GeoUtils.distanceKm(lat, lng, t.getLatitude(), t.getLongitude());
                    return mapToResponse(t, dist);
                })
                .filter(r -> r.getDistanceKm() <= rayonKm)
                .sorted(Comparator.comparingDouble(TerrainResponse::getDistanceKm))
                .collect(Collectors.toList());
    }

    // ───────────────── FILTER PRIX ─────────────────

    public List<TerrainResponse>
    getTerrainsByPrix(
            Double prix
    ) {

        return terrainRepository

                .findByPrixHeureLessThanEqual(prix)

                .stream()

                .map(this::mapToResponse)

                .collect(Collectors.toList());
    }

    // ───────────────── CURRENT GESTIONNAIRE ─────────────────

    private GestionnaireTerrain
    getCurrentGestionnaire() {

        Authentication authentication =

                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email =
                authentication.getName();

        return gestionnaireRepository
                .findByEmail(email)

                .orElseThrow(() ->

                        new RuntimeException(
                                "Gestionnaire introuvable"
                        )
                );
    }

    // ───────────────── MES TERRAINS ─────────────────
    public List<TerrainResponse> getMyTerrains() {

        GestionnaireTerrain gestionnaire =
                getCurrentGestionnaire();

        return terrainRepository
                .findByGestionnaire(gestionnaire)

                .stream()

                .map(this::mapToResponse)

                .collect(Collectors.toList());
    }

    // ───────────────── MAPPING ─────────────────

    private TerrainResponse mapToResponse(Terrain terrain) {
        return mapToResponse(terrain, null);
    }

    private TerrainResponse mapToResponse(Terrain terrain, Double distanceKm) {

        return TerrainResponse.builder()

                .id(
                        terrain.getId()
                )

                .nom(
                        terrain.getNom()
                )

                .localisation(
                        terrain.getLocalisation()
                )

                .latitude(terrain.getLatitude())

                .longitude(terrain.getLongitude())

                .distanceKm(distanceKm)

                .type(
                        terrain.getType()
                )

                .prixHeure(
                        terrain.getPrixHeure()
                )

                .description(
                        terrain.getDescription()
                )

                .imageUrl(
                        terrain.getImageUrl()
                )

                .statut(
                        terrain.getGestionnaire() == null
                                || Boolean.TRUE.equals(
                                terrain.getGestionnaire().getActif()
                        )
                                ? "ACTIF"
                                : "INACTIF"
                )

                .gestionnaireId(

                        terrain.getGestionnaire() != null

                                ?

                                terrain
                                        .getGestionnaire()
                                        .getId()

                                : null
                )

                .gestionnaireNom(
                        terrain.getGestionnaire() != null
                                ? terrain.getGestionnaire().getNom()
                                + " "
                                + terrain.getGestionnaire().getPrenom()
                                : null
                )

                .gestionnaireEmail(
                        terrain.getGestionnaire() != null
                                ? terrain.getGestionnaire().getEmail()
                                : null
                )

                .noteMoyenne(
                        terrain.getNoteMoyenne()
                )

                .build();
    }
}
