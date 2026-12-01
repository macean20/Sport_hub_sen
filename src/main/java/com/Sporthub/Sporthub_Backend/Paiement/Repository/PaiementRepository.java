package com.Sporthub.Sporthub_Backend.Paiement.Repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Paiement;
import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.StatutPaiement;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;

public interface PaiementRepository
        extends JpaRepository<Paiement, Long> {

    Optional<Paiement>
    findByTransactionId(String transactionId);

    List<Paiement>
    findByReservation_Terrain_Gestionnaire(GestionnaireTerrain gestionnaire);

    List<Paiement>
    findBySeanceCoach_Coach(Coach coach);

    Optional<Paiement>
    findFirstByReservationIdAndStatutIn(
            Long reservationId,
            List<StatutPaiement> statuts
    );

    Optional<Paiement>
    findFirstBySeanceCoachIdAndStatutIn(
            Long seanceCoachId,
            List<StatutPaiement> statuts
    );
}
