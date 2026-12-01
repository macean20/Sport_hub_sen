package com.Sporthub.Sporthub_Backend.SeanceCoach.Repository;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;

public interface SeanceCoachRepository
        extends JpaRepository<SeanceCoach, Long> {

    Page<SeanceCoach> findByClient(
            Client client,
            Pageable pageable
    );

    List<SeanceCoach> findByClient(
            Client client
    );

    List<SeanceCoach> findByCoach(
            Coach coach
    );

    Page<SeanceCoach> findByCoach(
            Coach coach,
            Pageable pageable
    );

    Optional<SeanceCoach>
    findByIdAndCoach(
            Long id,
            Coach coach
    );

    boolean existsByCoachIdAndDateSeanceAndHeureDebutLessThanAndHeureFinGreaterThanAndStatutNot(

            Long coachId,

            LocalDate dateSeance,

            LocalTime heureFin,

            LocalTime heureDebut,

            StatutSeance statut
    );

    Optional<SeanceCoach>
    findByCoachIdAndDateSeanceAndHeureDebutAndHeureFin(

            Long coachId,

            LocalDate dateSeance,

            LocalTime heureDebut,

            LocalTime heureFin
    );
}
