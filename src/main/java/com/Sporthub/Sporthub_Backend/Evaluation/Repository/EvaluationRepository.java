package com.Sporthub.Sporthub_Backend.Evaluation.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.Evaluation.Data.Evaluation;

public interface EvaluationRepository
        extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByTerrainId(
            Long terrainId
    );

    List<Evaluation> findByCoachId(
            Long coachId
    );

    boolean existsByReservationId(
            Long reservationId
    );

    boolean existsBySeanceCoachId(
            Long seanceCoachId
    );
}