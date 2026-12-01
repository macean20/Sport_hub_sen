package com.Sporthub.Sporthub_Backend.Reservation.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.List;

import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Shared.Util.SecurityUtils;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Disponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteRepository;

import com.Sporthub.Sporthub_Backend.Reservation.DTO.ReservationRequest;
import com.Sporthub.Sporthub_Backend.Reservation.DTO.ReservationResponse;

import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;

import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;

import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;

import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Repository.ClientRepository;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;
import com.Sporthub.Sporthub_Backend.Shared.Exception.BusinessRuleException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityNotFoundException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.ForbiddenOperationException;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor

public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;

    private final TerrainRepository terrainRepository;

    private final DisponibiliteRepository disponibiliteRepository;

    private final ClientRepository clientRepository;
    private final GestionnaireTerrainRepository gestionnaireRepository;
    // ───────────────── RESERVER ─────────────────

    public ReservationResponse reserver(
            ReservationRequest request
    ) {

        String email = SecurityUtils.getEmailConnecte();
        log.info("Demande de réservation : client={}, terrain={}, date={}", email, request.terrainId(), request.dateReservation());

        // ───────────────── CLIENT CONNECTE ─────────────────

        Client client =
                clientRepository
                        .findByEmail(email)
                        .orElseThrow(() -> new EntityNotFoundException("Client introuvable"));

        // ───────────────── TERRAIN ─────────────────

        Terrain terrain =
                terrainRepository
                        .findById(request.terrainId())
                        .orElseThrow(() -> new EntityNotFoundException("Terrain introuvable"));

        // ───────────────── VALIDATION HEURES ─────────────────

        if (!request.heureFin().isAfter(request.heureDebut())) {
            throw new BusinessRuleException("L'heure de fin doit être après l'heure de début");
        }

        // ───────────────── JOUR SEMAINE ─────────────────

        String jourSemaine =

                request.dateReservation()
                        .getDayOfWeek()
                        .name();

        // ───────────────── DISPONIBILITE ─────────────────

        Disponibilite disponibilite =

                disponibiliteRepository

.findByTerrainIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(

                        request.terrainId(),

                        jourSemaine,

                        request.dateReservation(),

                        request.dateReservation(),

                        request.heureDebut(),

                        request.heureFin()
                )

                .orElseThrow(() -> new BusinessRuleException("Aucune disponibilité trouvée pour ce créneau"));

        // ───────────────── VERIFIER PERIODE ─────────────────

        if (
                request.dateReservation().isBefore(
                        disponibilite.getDateDebut()
                )

                        ||

                        request.dateReservation().isAfter(
                                disponibilite.getDateFin()
                        )
        ) {

            throw new BusinessRuleException("Date hors période de disponibilité");
        }

        // ───────────────── VERIFIER CHEVAUCHEMENT ─────────────────

        boolean conflit =

                reservationRepository

.existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(

                        terrain.getId(),

                        request.dateReservation(),

                        request.heureFin(),

                        request.heureDebut()
                );

        if (conflit) {

            throw new BusinessRuleException("Ce créneau est déjà réservé");
        }

        // ───────────────── CALCUL MONTANT ─────────────────

        long dureeMinutes =

                Duration.between(

                        request.heureDebut(),

                        request.heureFin()

                ).toMinutes();

        double dureeHeures =
                dureeMinutes / 60.0;

        Double montant =
                dureeHeures * terrain.getPrixHeure();

        // ───────────────── CREATION RESERVATION ─────────────────

        Reservation reservation =

                Reservation.builder()

                        .dateReservation(
                                request.dateReservation()
                        )

                        .heureDebut(
                                request.heureDebut()
                        )

                        .heureFin(
                                request.heureFin()
                        )

                        .montantTotal(
                                montant
                        )

                        .statut(
                                StatutReservation.EN_ATTENTE
                        )

                        .client(client)

                        .terrain(terrain)

                        .disponibilite(disponibilite)

                        .paiementEffectue(false)

                        .build();

        Reservation savedReservation =
                reservationRepository.save(
                        reservation
                );

        return mapToResponse(savedReservation);
    }

    // ───────────────── MES RESERVATIONS ─────────────────

    public List<ReservationResponse> mesReservations() {

        String email = SecurityUtils.getEmailConnecte();

        Client client =
                clientRepository
                        .findByEmail(email)
                        .orElseThrow(() -> new EntityNotFoundException("Client introuvable"));

        return reservationRepository

                .findByClient(client)

                .stream()

                .map(this::mapToResponse)

                .toList();
    }
    

    // ───────────────── ACCEPTER / REFUSER RESERVATION ─────────────────

    public ReservationResponse accepter(Long reservationId) {

        Reservation reservation =
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow(() -> new EntityNotFoundException("Réservation introuvable"));

        GestionnaireTerrain gestionnaire = getCurrentGestionnaire();
        if (!reservation.getTerrain().getGestionnaire().getId().equals(gestionnaire.getId())) {
            throw new ForbiddenOperationException("Vous ne pouvez gérer que les réservations de vos propres terrains");
        }

        reservation.setStatut(
                StatutReservation.CONFIRMEE
        );

        return mapToResponse(
                reservationRepository.save(reservation)
        );
    }

    public ReservationResponse refuser(Long reservationId) {

        Reservation reservation =
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow(() -> new EntityNotFoundException("Réservation introuvable"));

        GestionnaireTerrain gestionnaire = getCurrentGestionnaire();
        if (!reservation.getTerrain().getGestionnaire().getId().equals(gestionnaire.getId())) {
            throw new ForbiddenOperationException("Vous ne pouvez gérer que les réservations de vos propres terrains");
        }

        reservation.setStatut(
                StatutReservation.REFUSEE
        );

        return mapToResponse(
                reservationRepository.save(reservation)
        );
    }
    //
    private GestionnaireTerrain getCurrentGestionnaire() {

    String email = SecurityUtils.getEmailConnecte();

    return gestionnaireRepository
            .findByEmail(email)

            .orElseThrow(() -> new EntityNotFoundException("Gestionnaire introuvable"));
}
    public List<ReservationResponse> getReservationsGestionnaire() {

    GestionnaireTerrain gestionnaire =
            getCurrentGestionnaire();

    return reservationRepository

            .findByTerrainGestionnaire(
                    gestionnaire
            )

            .stream()

            .map(this::mapToResponse)

            .toList();
}

    // ───────────────── CHECK DISPONIBILITE ─────────────────

    public Boolean verifierDisponibilite(

            Long terrainId,

            LocalDate date,

            LocalTime heureDebut,

            LocalTime heureFin
    ) {

        // ───────────────── VALIDATION HEURES ─────────────────

        if (!heureFin.isAfter(heureDebut)) {

            return false;
        }

        String jourSemaine =
                date.getDayOfWeek().name();

        Disponibilite disponibilite =

                disponibiliteRepository

                        .findByTerrainIdAndJourSemaineAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(

                                terrainId,

                                jourSemaine,

                                heureDebut,

                                heureFin
                        )

                        .orElse(null);

        if (disponibilite == null) {

            return false;
        }

        // ───────────────── VERIFIER PERIODE ─────────────────

        if (
                date.isBefore(disponibilite.getDateDebut())

                        ||

                        date.isAfter(disponibilite.getDateFin())
        ) {

            return false;
        }

        // ───────────────── VERIFIER CHEVAUCHEMENT ─────────────────

        boolean conflit =

                reservationRepository

.existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(

                        terrainId,

                        date,

                        heureFin,

                        heureDebut
                );

        return !conflit;
    }

    // ───────────────── DTO MAPPING ─────────────────

    private ReservationResponse mapToResponse(
            Reservation reservation
    ) {

        return ReservationResponse.builder()

                .id(
                        reservation.getId()
                )

                .dateReservation(
                        reservation.getDateReservation()
                )

                .heureDebut(
                        reservation.getHeureDebut()
                )

                .heureFin(
                        reservation.getHeureFin()
                )

                .montantTotal(
                        reservation.getMontantTotal()
                )

                .statut(
                        reservation.getStatut()
                )
                
                .paiementEffectue(
                        reservation.getPaiementEffectue()
                )

                // CLIENT

                .clientId(
                        reservation.getClient().getId()
                )

                .nomClient(
                        reservation.getClient().getNom()
                                + " "
                                + reservation.getClient().getPrenom()
                )

                // TERRAIN

                .terrainId(
                        reservation.getTerrain().getId()
                )

                .nomTerrain(
                        reservation.getTerrain().getNom()
                )

                .localisationTerrain(
                        reservation.getTerrain().getLocalisation()
                )

                .build();
    }
}
