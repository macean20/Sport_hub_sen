package com.Sporthub.Sporthub_Backend.Paiement.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Paiement;
import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.StatutPaiement;
import com.Sporthub.Sporthub_Backend.Paiement.Dto.PaiementRequest;
import com.Sporthub.Sporthub_Backend.Paiement.Dto.PaiementResponse;
import com.Sporthub.Sporthub_Backend.Paiement.Repository.PaiementRepository;

import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;
import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;

import com.Sporthub.Sporthub_Backend.Shared.Exception.BusinessRuleException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class PaiementService {

    private static final List<StatutPaiement> STATUTS_REUTILISABLES =
            List.of(
                    StatutPaiement.EN_ATTENTE,
                    StatutPaiement.ECHEC
            );

    private final PaiementRepository paiementRepository;

    private final ReservationRepository reservationRepository;

    private final SeanceCoachRepository seanceCoachRepository;

    private final PayDunyaService payDunyaService;

    private final CoachRepository coachRepository;

    private final GestionnaireTerrainRepository gestionnaireTerrainRepository;

    public PaiementResponse payer(
            PaiementRequest request
    ) {

        Reservation reservation = null;

        SeanceCoach seanceCoach = null;

        Double montant;

        String description;

        // ───────────────── PAIEMENT RESERVATION ─────────────────

        if (request.reservationId() != null) {

            reservation =
                    reservationRepository
                            .findById(request.reservationId())
                            .orElseThrow(() -> new EntityNotFoundException("Réservation introuvable"));

            // ───────────────── VERIFICATION ─────────────────

            if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
                throw new BusinessRuleException("La réservation doit être confirmée avant paiement");
            }

            Paiement paiementExistant =
                    paiementRepository
                            .findFirstByReservationIdAndStatutIn(
                                    request.reservationId(),
                                    STATUTS_REUTILISABLES
                            )
                            .orElse(null);

            if (paiementExistant != null) {

                return mapToResponse(paiementExistant);
            }

            montant =
                    reservation.getMontantTotal();

            description =
                    "Paiement réservation terrain";
        }

        // ───────────────── PAIEMENT SEANCE COACH ─────────────────

        else if (request.seanceCoachId() != null) {

            seanceCoach =
                    seanceCoachRepository
                            .findById(request.seanceCoachId())
                            .orElseThrow(() -> new EntityNotFoundException("Séance coach introuvable"));

            // ───────────────── VERIFICATION ─────────────────

            if (seanceCoach.getStatut() != StatutSeance.CONFIRMEE) {
                throw new BusinessRuleException("La séance doit être confirmée avant paiement");
            }

            Paiement paiementExistant =
                    paiementRepository
                            .findFirstBySeanceCoachIdAndStatutIn(
                                    request.seanceCoachId(),
                                    STATUTS_REUTILISABLES
                            )
                            .orElse(null);

            if (paiementExistant != null) {

                return mapToResponse(paiementExistant);
            }

            montant =
                    seanceCoach.getMontant();

            description =
                    "Paiement séance coach";
        }

        // ───────────────── AUCUN SERVICE ─────────────────

        else {
            throw new BusinessRuleException("Aucun service à payer");
        }

        // ───────────────── GENERATION PAYDUNYA ─────────────────

        String transactionId =
                UUID.randomUUID().toString();

        String paymentUrl =

                payDunyaService.createInvoice(

                        description,

                        montant,

                        transactionId
                );

        // ───────────────── CREATION PAIEMENT ─────────────────

        Paiement paiement =

                Paiement.builder()

                        .montant(
                                montant
                        )

                        .transactionId(
                                transactionId
                        )

                        .paymentUrl(
                                paymentUrl
                        )

                        .datePaiement(
                                LocalDateTime.now()
                        )

                        .methode(
                                request.methode()
                        )

                        .statut(
                                StatutPaiement.EN_ATTENTE
                        )

                        .reservation(
                                reservation
                        )

                        .seanceCoach(
                                seanceCoach
                        )

                        .build();

        paiementRepository.save(
                paiement
        );

        // ───────────────── RESPONSE ─────────────────

        return PaiementResponse.builder()

                .id(
                        paiement.getId()
                )

                .montant(
                        paiement.getMontant()
                )

                .transactionId(
                        paiement.getTransactionId()
                )

                .paymentUrl(
                        paiement.getPaymentUrl()
                )

                .statut(
                        paiement.getStatut()
                )

                .build();
    }

    // ───────────────── VALIDATION PAIEMENT ─────────────────

    public void validerPaiement(
            String transactionId
    ) {

        Paiement paiement =

                paiementRepository
                        .findByTransactionId(
                                transactionId
                        )
                        .orElseThrow(() -> new EntityNotFoundException("Paiement introuvable"));

        paiement.setStatut(
                StatutPaiement.SUCCES
        );

        // ───────────────── RESERVATION ─────────────────

        if (
                paiement.getReservation() != null
        ) {

            Reservation reservation =
                    paiement.getReservation();

            reservation.setPaiementEffectue(
                    true
            );

            reservationRepository.save(
                    reservation
            );
        }

        // ───────────────── SEANCE COACH ─────────────────

        if (
                paiement.getSeanceCoach() != null
        ) {

            SeanceCoach seanceCoach =
                    paiement.getSeanceCoach();

            seanceCoach.setPaiementEffectue(
                    true
            );

            seanceCoachRepository.save(
                    seanceCoach
            );
        }

        paiementRepository.save(
                paiement
        );
    }

    public PaiementResponse simulerPaiement(
            String transactionId,
            boolean success
    ) {

        Paiement paiement =

                paiementRepository
                        .findByTransactionId(
                                transactionId
                        )
                        .orElseThrow(() -> new EntityNotFoundException("Paiement introuvable"));

        if (success) {

            validerPaiement(transactionId);

            Paiement updated =
                    paiementRepository
                            .findByTransactionId(transactionId)
                            .orElseThrow();

            return mapToResponse(updated);
        }

        paiement.setStatut(
                StatutPaiement.ECHEC
        );

        return mapToResponse(
                paiementRepository.save(paiement)
        );
    }

    // ───────────────── PAIEMENTS DU GESTIONNAIRE ─────────────────

    public List<PaiementResponse> paiementsGestionnaireConnecte() {

        return paiementRepository
                .findByReservation_Terrain_Gestionnaire(
                        getGestionnaireConnecte()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ───────────────── PAIEMENTS DU COACH ─────────────────

    public List<PaiementResponse> paiementsCoachConnecte() {

        return paiementRepository
                .findBySeanceCoach_Coach(
                        getCoachConnecte()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Coach getCoachConnecte() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        return coachRepository
                .findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Coach introuvable"));
    }

    private GestionnaireTerrain getGestionnaireConnecte() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        return gestionnaireTerrainRepository
                .findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Gestionnaire introuvable"));
    }

    private PaiementResponse mapToResponse(Paiement paiement) {

        return PaiementResponse.builder()
                .id(paiement.getId())
                .montant(paiement.getMontant())
                .transactionId(paiement.getTransactionId())
                .paymentUrl(paiement.getPaymentUrl())
                .statut(paiement.getStatut())
                .build();
    }
}
