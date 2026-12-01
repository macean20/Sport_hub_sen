package com.Sporthub.Sporthub_Backend.Admin.DTO;

import java.time.LocalDateTime;
import java.util.List;

import com.Sporthub.Sporthub_Backend.Evaluation.Data.Enum.CritereEvaluation;

import lombok.Builder;

@Builder
public record AdminEvaluationResponse(

        Long id,

        Integer note,

        List<CritereEvaluation> criteres,

        LocalDateTime dateEvaluation,

        Long clientId,

        String clientNom,

        String clientEmail,

        Long terrainId,

        String terrainNom,

        Long coachId,

        String coachNom,

        Long reservationId,

        Long seanceCoachId
) {
}
