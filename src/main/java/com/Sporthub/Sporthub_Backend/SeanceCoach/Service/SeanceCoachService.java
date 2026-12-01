package com.Sporthub.Sporthub_Backend.SeanceCoach.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.DisponibiliteCoach;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;

import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteCoachRepository;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Dto.SeanceCoachRequest;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Dto.SeanceCoachResponse;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;

import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;

import com.Sporthub.Sporthub_Backend.User.Repository.ClientRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
import com.Sporthub.Sporthub_Backend.Shared.Exception.BusinessRuleException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class SeanceCoachService {

    private static final Logger log = LoggerFactory.getLogger(SeanceCoachService.class);

    private final SeanceCoachRepository seanceCoachRepository;

    private final DisponibiliteCoachRepository disponibiliteCoachRepository;

    private final ClientRepository clientRepository;

    private final CoachRepository coachRepository;


    // ───────────────── RESERVER ─────────────────

    public SeanceCoachResponse reserver(
            SeanceCoachRequest request
    ) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        Client client =
                clientRepository
                        .findByEmail(email)
                        .orElseThrow(() -> new EntityNotFoundException("Client introuvable"));

        Coach coach =
                coachRepository
                        .findById(request.coachId())
                        .orElseThrow(() -> new EntityNotFoundException("Coach introuvable"));

        String jourSemaine =
                request.dateSeance()
                        .getDayOfWeek()
                        .name();

        if (!request.heureFin().isAfter(request.heureDebut())) {
            throw new BusinessRuleException("L'heure de fin doit être après l'heure de début");
        }

        DisponibiliteCoach disponibilite =

                disponibiliteCoachRepository

                        .findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(

                                coach.getId(),

                                jourSemaine,

                                request.dateSeance(),

                                request.dateSeance(),

                                request.heureDebut(),

                                request.heureFin()
                        )

                        .orElseThrow(() -> new BusinessRuleException("Coach indisponible sur ce créneau"));

        if (disponibilite.getStatut() != StatutDisponibilite.DISPONIBLE) {
            throw new BusinessRuleException("Créneau indisponible");
        }

        boolean dejaReserve =

                seanceCoachRepository

                        .existsByCoachIdAndDateSeanceAndHeureDebutLessThanAndHeureFinGreaterThanAndStatutNot(

                                coach.getId(),

                                request.dateSeance(),

                                request.heureFin(),

                                request.heureDebut(),

                                StatutSeance.REFUSEE
                        );

        if (dejaReserve) {
            throw new BusinessRuleException("Créneau déjà réservé");
        }

        long dureeMinutes =
                Duration.between(
                        request.heureDebut(),
                        request.heureFin()
                ).toMinutes();

        double dureeHeures =
                dureeMinutes / 60.0;

        Double montant =
                dureeHeures * coach.getTarif();

        SeanceCoach seance =

                SeanceCoach.builder()

                        .dateSeance(
                                request.dateSeance()
                        )

                        .heureDebut(
                                request.heureDebut()
                        )

                        .heureFin(
                                request.heureFin()
                        )

                        .montant(
                                montant
                        )

                        .statut(
                                StatutSeance.EN_ATTENTE
                        )

                        .paiementEffectue(false)

                        .client(client)

                        .coach(coach)

                        .disponibiliteCoach(disponibilite)

                        .build();

        return mapToResponse(
                seanceCoachRepository.save(seance)
        );
    }

    // ───────────────── SEANCES DU COACH ─────────────────

    public PageResponse<SeanceCoachResponse> mesSeancesCoach(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return PageResponse.fromPage(
                seanceCoachRepository
                        .findByCoach(getCoachConnecte(), pageable)
                        .map(this::mapToResponse)
        );
    }

    public Boolean verifierDisponibilite(
            Long coachId,
            LocalDate date,
            LocalTime heureDebut,
            LocalTime heureFin
    ) {

        if (!heureFin.isAfter(heureDebut)) {

            return false;
        }

        String jourSemaine =
                date.getDayOfWeek().name();

        DisponibiliteCoach disponibilite =
                disponibiliteCoachRepository
                        .findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                                coachId,
                                jourSemaine,
                                date,
                                date,
                                heureDebut,
                                heureFin
                        )
                        .orElse(null);

        if (
                disponibilite == null
                        || disponibilite.getStatut() != StatutDisponibilite.DISPONIBLE
        ) {

            return false;
        }

        boolean dejaReserve =
                seanceCoachRepository
                        .existsByCoachIdAndDateSeanceAndHeureDebutLessThanAndHeureFinGreaterThanAndStatutNot(
                                coachId,
                                date,
                                heureFin,
                                heureDebut,
                                StatutSeance.REFUSEE
                        );

        return !dejaReserve;
    }

    // ───────────────── ACCEPTER / REFUSER ─────────────────

    public SeanceCoachResponse accepter(Long seanceId) {

        SeanceCoach seance = getSeanceDuCoach(seanceId);

        seance.setStatut(StatutSeance.CONFIRMEE);

        return mapToResponse(
                seanceCoachRepository.save(seance)
        );
    }

    public SeanceCoachResponse refuser(Long seanceId) {

        SeanceCoach seance = getSeanceDuCoach(seanceId);

        seance.setStatut(StatutSeance.REFUSEE);

        return mapToResponse(
                seanceCoachRepository.save(seance)
        );
    }

    private SeanceCoach getSeanceDuCoach(Long seanceId) {

        return seanceCoachRepository
                .findByIdAndCoach(seanceId, getCoachConnecte())
                .orElseThrow(() -> new EntityNotFoundException("Séance coach introuvable"));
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

    // ───────────────── MES SEANCES ─────────────────

    public PageResponse<SeanceCoachResponse> mesSeances(int page, int size) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        Client client =
                clientRepository
                        .findByEmail(email)
                        .orElseThrow(() -> new EntityNotFoundException("Client introuvable"));

        Pageable pageable = PageRequest.of(page, size);

        return PageResponse.fromPage(
                seanceCoachRepository
                        .findByClient(client, pageable)
                        .map(this::mapToResponse)
        );
    }

    // ───────────────── DTO ─────────────────

    private SeanceCoachResponse mapToResponse(
            SeanceCoach seance
    ) {

        return SeanceCoachResponse.builder()

                .id(
                        seance.getId()
                )

                .dateSeance(
                        seance.getDateSeance()
                )

                .heureDebut(
                        seance.getHeureDebut()
                )

                .heureFin(
                        seance.getHeureFin()
                )

                .montant(
                        seance.getMontant()
                )

                .statut(
                        seance.getStatut()
                )

                .clientId(
                        seance.getClient().getId()
                )

                .nomClient(
                        seance.getClient().getNom()
                                + " "
                                + seance.getClient().getPrenom()
                )

                .coachId(
                        seance.getCoach().getId()
                )

                .nomCoach(
                        seance.getCoach().getNom()
                                + " "
                                + seance.getCoach().getPrenom()
                )

                .paiementEffectue(
                        seance.getPaiementEffectue()
                )

                .build();
    }
}
