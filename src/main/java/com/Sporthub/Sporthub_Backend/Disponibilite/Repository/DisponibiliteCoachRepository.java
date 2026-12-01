package com.Sporthub.Sporthub_Backend.Disponibilite.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.DisponibiliteCoach;

public interface DisponibiliteCoachRepository
        extends JpaRepository<DisponibiliteCoach, Long> {

    List<DisponibiliteCoach> findByCoachId(Long coachId);

    boolean existsByCoachIdAndJourSemaineAndHeureDebutLessThanAndHeureFinGreaterThan(
            Long coachId,
            String jourSemaine,
            LocalTime heureFin,
            LocalTime heureDebut
    );

    boolean existsByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanAndHeureFinGreaterThan(
            Long coachId,
            String jourSemaine,
            LocalDate dateFin,
            LocalDate dateDebut,
            LocalTime heureFin,
            LocalTime heureDebut
    );

    Optional<DisponibiliteCoach>
    findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
            Long coachId,
            String jourSemaine,
            LocalDate dateSeance,
            LocalDate dateSeance2,
            LocalTime heureDebut,
            LocalTime heureFin
    );
}
