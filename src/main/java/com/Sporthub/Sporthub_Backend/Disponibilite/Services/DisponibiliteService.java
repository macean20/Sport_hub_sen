package com.Sporthub.Sporthub_Backend.Disponibilite.Services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Disponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.DisponibiliteCoach;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteCoachRequest;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteRequest;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteResponse;
import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteRepository;
import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteCoachRepository;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
import com.Sporthub.Sporthub_Backend.Shared.Exception.BusinessRuleException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class DisponibiliteService {

    private static final Logger log = LoggerFactory.getLogger(DisponibiliteService.class);

    private final DisponibiliteRepository disponibiliteRepository;

    private final DisponibiliteCoachRepository disponibiliteCoachRepository;

    private final TerrainRepository terrainRepository;

    private final CoachRepository coachRepository;

    // ───────────────── AJOUTER DISPONIBILITE ─────────────────

    public DisponibiliteResponse ajouterDisponibilite(
            DisponibiliteRequest request
    ) {

        Terrain terrain = terrainRepository
                .findById(request.terrainId())
                .orElseThrow(() -> new EntityNotFoundException("Terrain introuvable"));

        // ───────────────── VERIFICATION CHEVAUCHEMENT ─────────────────

        boolean existe =

        disponibiliteRepository

                .existsByTerrainIdAndJourSemaineAndHeureDebutLessThanAndHeureFinGreaterThan(

                        request.terrainId(),

                        request.jourSemaine(),

                        request.heureFin(),

                        request.heureDebut()
                );
        if (existe) {
            throw new BusinessRuleException("Ce créneau existe déjà");
        }

        Disponibilite disponibilite =
                Disponibilite.builder()

                        .jourSemaine(
                                request.jourSemaine()
                        )

                        .dateDebut(
                                request.dateDebut()
                        )

                        .dateFin(
                                request.dateFin()
                        )

                        .heureDebut(
                                request.heureDebut()
                        )

                        .heureFin(
                                request.heureFin()
                        )

                        .statut(
                                StatutDisponibilite.DISPONIBLE
                        )

                        .terrain(terrain)

                        .build();

        Disponibilite saved =
                disponibiliteRepository.save(
                        disponibilite
                );

        return mapToResponse(saved);
    }

    // ───────────────── DISPONIBILITES TERRAIN ─────────────────

    public List<DisponibiliteResponse>
    getDisponibilitesTerrain(
            Long terrainId
    ) {

        return disponibiliteRepository
                .findByTerrainId(terrainId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ───────────────── DISPONIBILITES DISPONIBLES ─────────────────

    public List<DisponibiliteResponse>
    getDisponibilitesDisponibles(
            Long terrainId
    ) {

        return disponibiliteRepository
                .findByTerrainIdAndStatut(
                        terrainId,
                        StatutDisponibilite.DISPONIBLE
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ───────────────── AJOUTER DISPONIBILITE COACH ─────────────────

    public DisponibiliteResponse ajouterDisponibiliteCoach(
            DisponibiliteCoachRequest request
    ) {

        Coach coach = getCoachConnecte();

        if (!request.heureFin().isAfter(request.heureDebut())) {
            throw new BusinessRuleException("L'heure de fin doit être après l'heure de début");
        }

        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new BusinessRuleException("La date de fin doit être après la date de début");
        }

        boolean existe =
                disponibiliteCoachRepository
                        .existsByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanAndHeureFinGreaterThan(
                                coach.getId(),
                                request.jourSemaine(),
                                request.dateFin(),
                                request.dateDebut(),
                                request.heureFin(),
                                request.heureDebut()
                        );

        if (existe) {
            throw new BusinessRuleException("Ce créneau existe déjà");
        }

        DisponibiliteCoach disponibilite =
                DisponibiliteCoach.builder()
                        .jourSemaine(request.jourSemaine())
                        .dateDebut(request.dateDebut())
                        .dateFin(request.dateFin())
                        .heureDebut(request.heureDebut())
                        .heureFin(request.heureFin())
                        .statut(StatutDisponibilite.DISPONIBLE)
                        .coach(coach)
                        .build();

        return mapToResponse(
                disponibiliteCoachRepository.save(disponibilite)
        );
    }

    // ───────────────── SUPPRIMER DISPONIBILITE ─────────────────

    public void supprimerDisponibilite(
            Long id
    ) {

        Disponibilite disponibilite =
                disponibiliteRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Disponibilité introuvable"
                                )
                        );

        disponibiliteRepository.delete(disponibilite);
    }

    // ───────────────── MODIFIER STATUT ─────────────────

    public DisponibiliteResponse changerStatut(
            Long id,
            StatutDisponibilite statut
    ) {

        Disponibilite disponibilite =
                disponibiliteRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Disponibilité introuvable"
                                )
                        );

        disponibilite.setStatut(statut);

        Disponibilite updated =
                disponibiliteRepository.save(disponibilite);

        return mapToResponse(updated);
    }

    // ───────────────── MAPPER ─────────────────

    
    public List<DisponibiliteResponse>
getDisponibilitesCoach(
        Long coachId
) {

    return disponibiliteCoachRepository

            .findByCoachId(coachId)

            .stream()

            .map(this::mapToResponse)

            .toList();
}

public List<DisponibiliteResponse>
mesDisponibilitesCoach() {

    return disponibiliteCoachRepository
            .findByCoachId(getCoachConnecte().getId())
            .stream()
            .map(this::mapToResponse)
            .toList();
}

private Coach getCoachConnecte() {

    Authentication authentication =
            SecurityContextHolder
                    .getContext()
                    .getAuthentication();

    String email = authentication.getName();

    return coachRepository
            .findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException(
                            "Coach introuvable"
                    )
            );
}

private DisponibiliteResponse mapToResponse(
        DisponibiliteCoach disponibilite
) {

    return DisponibiliteResponse.builder()

            .id(
                    disponibilite.getId()
            )

            .jourSemaine(
                    disponibilite.getJourSemaine()
            )

            .dateDebut(
                    disponibilite.getDateDebut()
            )

            .dateFin(
                    disponibilite.getDateFin()
            )

            .heureDebut(
                    disponibilite.getHeureDebut()
            )

            .heureFin(
                    disponibilite.getHeureFin()
            )

            .statut(
                    disponibilite.getStatut()
            )

            .coachId(
                    disponibilite.getCoach() != null
                            ? disponibilite.getCoach().getId()
                            : null
            )

            .nomCoach(
                    disponibilite.getCoach() != null
                            ? disponibilite.getCoach().getNom()
                            : null
            )

            .build();
}


private DisponibiliteResponse mapToResponse(
        Disponibilite disponibilite
) {

    return DisponibiliteResponse.builder()

            .id(
                    disponibilite.getId()
            )

            .jourSemaine(
                    disponibilite.getJourSemaine()
            )

            .dateDebut(
                    disponibilite.getDateDebut()
            )

            .dateFin(
                    disponibilite.getDateFin()
            )

            .heureDebut(
                    disponibilite.getHeureDebut()
            )

            .heureFin(
                    disponibilite.getHeureFin()
            )

            .statut(
                    disponibilite.getStatut()
            )

            // ───────────────── TERRAIN ─────────────────

            .terrainId(

                    disponibilite.getTerrain() != null

                            ?

                            disponibilite
                                    .getTerrain()
                                    .getId()

                            : null
            )

            .nomTerrain(

                    disponibilite.getTerrain() != null

                            ?

                            disponibilite
                                    .getTerrain()
                                    .getNom()

                            : null
            )

            // ───────────────── COACH ─────────────────

            .coachId(

                    disponibilite.getCoach() != null

                            ?

                            disponibilite
                                    .getCoach()
                                    .getId()

                            : null
            )

            .nomCoach(

                    disponibilite.getCoach() != null

                            ?

                            disponibilite
                                    .getCoach()
                                    .getNom()

                            : null
            )

            .build();
}


}
