package com.Sporthub.Sporthub_Backend.Evaluation.DTO;

import java.util.List;

import com.Sporthub.Sporthub_Backend.Evaluation.Data.Enum.CritereEvaluation;

import lombok.Builder;

@Builder

public record EvaluationResponse(

        Long id,

        Integer note,

        List<CritereEvaluation> criteres,

        String nomClient,

        Long terrainId,

        String nomTerrain,

        Long coachId,

        String nomCoach

) {}
