package com.Sporthub.Sporthub_Backend.Paiement.Dto;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.StatutPaiement;

import lombok.Builder;

@Builder

public record PaiementResponse(

        Long id,

        Double montant,

        String transactionId,

        String paymentUrl,

        StatutPaiement statut

) {
}