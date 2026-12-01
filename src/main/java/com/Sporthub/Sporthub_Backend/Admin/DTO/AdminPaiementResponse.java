package com.Sporthub.Sporthub_Backend.Admin.DTO;

import java.time.LocalDateTime;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.MethodePaiement;
import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.StatutPaiement;

import lombok.Builder;

@Builder
public record AdminPaiementResponse(

        Long id,

        Double montant,

        String transactionId,

        String paymentUrl,

        LocalDateTime datePaiement,

        MethodePaiement methode,

        StatutPaiement statut,

        Long reservationId,

        Long seanceCoachId,

        Long clientId,

        String clientNom,

        String clientEmail,

        Long prestataireId,

        String prestataireNom,

        String typeService
) {
}
