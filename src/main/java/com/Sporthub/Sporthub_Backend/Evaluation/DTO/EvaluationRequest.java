package com.Sporthub.Sporthub_Backend.Evaluation.DTO;

import java.util.List;

import com.Sporthub.Sporthub_Backend.Evaluation.Data.Enum.CritereEvaluation;

public record EvaluationRequest(

        Integer note,

        List<CritereEvaluation> criteres,

        Long reservationId,

        Long seanceCoachId

) {}
