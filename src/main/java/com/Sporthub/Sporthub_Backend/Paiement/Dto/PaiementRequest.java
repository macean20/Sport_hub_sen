package com.Sporthub.Sporthub_Backend.Paiement.Dto;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.MethodePaiement;

public record PaiementRequest(

        Long reservationId,

        Long seanceCoachId,

        MethodePaiement methode

) {
}