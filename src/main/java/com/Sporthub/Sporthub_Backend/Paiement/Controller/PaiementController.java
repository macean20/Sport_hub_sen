package com.Sporthub.Sporthub_Backend.Paiement.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.Sporthub.Sporthub_Backend.Paiement.Dto.PaiementRequest;
import com.Sporthub.Sporthub_Backend.Paiement.Dto.PaiementResponse;
import com.Sporthub.Sporthub_Backend.Paiement.Service.PaiementService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor

public class PaiementController {

    private final PaiementService paiementService;

    // ───────────────── PAYER ─────────────────

    @PostMapping

    public ResponseEntity<PaiementResponse>
    payer(

            @RequestBody
            PaiementRequest request
    ) {

        return ResponseEntity.ok(

                paiementService.payer(request)
        );
    }

    // ───────────────── MOCK SUCCESS ─────────────────

    @PutMapping("/success/{transactionId}")

    public ResponseEntity<String>
    success(

            @PathVariable
            String transactionId
    ) {

        paiementService
                .validerPaiement(transactionId);

        return ResponseEntity.ok(
            "Paiement validé"
        );
    }

    // ───────────────── PAIEMENTS DU GESTIONNAIRE CONNECTE ─────────────────

    @PutMapping("/simulate/success/{transactionId}")
    public ResponseEntity<PaiementResponse>
    simulateSuccess(

            @PathVariable
            String transactionId
    ) {

        return ResponseEntity.ok(
                paiementService.simulerPaiement(
                        transactionId,
                        true
                )
        );
    }

    @PutMapping("/simulate/fail/{transactionId}")
    public ResponseEntity<PaiementResponse>
    simulateFail(

            @PathVariable
            String transactionId
    ) {

        return ResponseEntity.ok(
                paiementService.simulerPaiement(
                        transactionId,
                        false
                )
        );
    }

    @GetMapping("/gestionnaire/me")
    @PreAuthorize("hasRole('GESTIONNAIRE')")
    public ResponseEntity<List<PaiementResponse>>
    paiementsGestionnaireConnecte() {

        return ResponseEntity.ok(
                paiementService.paiementsGestionnaireConnecte()
        );
    }

    // ───────────────── PAIEMENTS DU COACH CONNECTE ─────────────────

    @GetMapping("/coach/me")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<List<PaiementResponse>>
    paiementsCoachConnecte() {

        return ResponseEntity.ok(
                paiementService.paiementsCoachConnecte()
        );
    }
}
