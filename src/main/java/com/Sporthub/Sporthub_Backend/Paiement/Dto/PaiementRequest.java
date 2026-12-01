package com.Sporthub.Sporthub_Backend.Paiement.Dto;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.MethodePaiement;
import jakarta.validation.constraints.NotNull;

public record PaiementRequest(

        Long reservationId,

        Long seanceCoachId,

        @NotNull(message = "La méthode de paiement est obligatoire")
        MethodePaiement methode

) {
}