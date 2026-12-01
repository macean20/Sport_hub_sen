package com.Sporthub.Sporthub_Backend.Evaluation.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.Sporthub.Sporthub_Backend.Evaluation.Data.Enum.CritereEvaluation;
import com.Sporthub.Sporthub_Backend.Evaluation.DTO.EvaluationRequest;
import com.Sporthub.Sporthub_Backend.Evaluation.DTO.EvaluationResponse;
import com.Sporthub.Sporthub_Backend.Evaluation.Service.EvaluationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/evaluations")

@RequiredArgsConstructor

public class EvaluationController {

    private final EvaluationService evaluationService;

    // ───────────────── CREER ─────────────────

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")

    public ResponseEntity<EvaluationResponse>
    creerEvaluation(

            @RequestBody @Valid
            EvaluationRequest request
    ) {

        return ResponseEntity.ok(

                evaluationService
                        .creerEvaluation(request)
        );
    }

    @GetMapping("/criteres")

    public ResponseEntity<List<CritereEvaluation>>
    criteresEvaluation() {

        return ResponseEntity.ok(
                List.of(CritereEvaluation.values())
        );
    }

    // ───────────────── TERRAIN ─────────────────

    @GetMapping("/terrain/{terrainId}")

    public ResponseEntity<List<EvaluationResponse>>
    evaluationsTerrain(

            @PathVariable
            Long terrainId
    ) {

        return ResponseEntity.ok(

                evaluationService
                        .getEvaluationsTerrain(terrainId)
        );
    }

    // ───────────────── COACH ─────────────────

    @GetMapping("/coach/{coachId}")

    public ResponseEntity<List<EvaluationResponse>>
    evaluationsCoach(

            @PathVariable
            Long coachId
    ) {

        return ResponseEntity.ok(

                evaluationService
                        .getEvaluationsCoach(coachId)
        );
    }
}
