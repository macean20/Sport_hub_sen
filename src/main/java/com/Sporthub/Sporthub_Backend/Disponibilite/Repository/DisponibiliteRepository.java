package com.Sporthub.Sporthub_Backend.Disponibilite.Repository;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Disponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;

public interface DisponibiliteRepository
        extends JpaRepository<Disponibilite, Long> {

    // ───────────────── DISPONIBILITES D'UN TERRAIN ─────────────────

    List<Disponibilite> findByTerrainId(
            Long terrainId
    );

    // ───────────────── DISPONIBILITES PAR STATUT ─────────────────

    List<Disponibilite> findByTerrainIdAndStatut(
            Long terrainId,
            StatutDisponibilite statut
    );

    // ───────────────── VERIFIER CHEVAUCHEMENT ─────────────────

    boolean existsByTerrainIdAndJourSemaineAndHeureDebutLessThanAndHeureFinGreaterThan(

            Long terrainId,

            String jourSemaine,

            LocalTime heureFin,

            LocalTime heureDebut
    );

    // ───────────────── TROUVER CRENEAU EXACT ─────────────────

    Optional<Disponibilite>
    findByTerrainIdAndJourSemaineAndHeureDebutAndHeureFin(

            Long terrainId,

            String jourSemaine,

            LocalTime heureDebut,

            LocalTime heureFin
    );

    // ───────────────── VERIFIER SI LE CRENEAU EST DANS LA PLAGE ─────────────────

    Optional<Disponibilite>
    findByTerrainIdAndJourSemaineAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(

            Long terrainId,

            String jourSemaine,

            LocalTime heureDebut,

            LocalTime heureFin
    );

    // ───────────────── VERIFIER PERIODE VALIDITE ─────────────────

    List<Disponibilite>
    findByTerrainIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(

            Long terrainId,

            LocalDate date1,

            LocalDate date2
    );

    Optional<Disponibilite>
findByCoachIdAndJourSemaineAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(

        Long coachId,

        String jourSemaine,

        LocalTime heureDebut,

        LocalTime heureFin
);

boolean existsByCoachIdAndJourSemaineAndHeureDebutLessThanAndHeureFinGreaterThan(

        Long coachId,

        String jourSemaine,

        LocalTime heureFin,

        LocalTime heureDebut
);

List<Disponibilite>
findByCoachId(Long coachId);

    

Optional<Disponibilite>

findByTerrainIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(

        Long terrainId,

        String jourSemaine,

        LocalDate dateReservation,

        LocalDate dateReservation2,

        LocalTime heureDebut,

        LocalTime heureFin
);
}
