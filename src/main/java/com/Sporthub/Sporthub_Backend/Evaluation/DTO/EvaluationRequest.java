package com.Sporthub.Sporthub_Backend.Evaluation.DTO;

import java.util.List;

import com.Sporthub.Sporthub_Backend.Evaluation.Data.Enum.CritereEvaluation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EvaluationRequest(

        @NotNull(message = "La note est obligatoire")
        @Min(value = 1, message = "La note doit être au minimum 1")
        @Max(value = 5, message = "La note doit être au maximum 5")
        Integer note,

        @NotNull(message = "Les critères sont obligatoires")
        List<CritereEvaluation> criteres,

        Long reservationId,

        Long seanceCoachId

) {}
