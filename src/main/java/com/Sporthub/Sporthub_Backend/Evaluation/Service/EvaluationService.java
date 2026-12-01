package com.Sporthub.Sporthub_Backend.Evaluation.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Evaluation.DTO.EvaluationRequest;
import com.Sporthub.Sporthub_Backend.Evaluation.DTO.EvaluationResponse;
import com.Sporthub.Sporthub_Backend.Evaluation.Data.Evaluation;
import com.Sporthub.Sporthub_Backend.Evaluation.Repository.EvaluationRepository;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;
import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Repository.ClientRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
import com.Sporthub.Sporthub_Backend.Shared.Exception.BusinessRuleException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityNotFoundException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.ForbiddenOperationException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private static final Logger log = LoggerFactory.getLogger(EvaluationService.class);

    private final EvaluationRepository evaluationRepository;

    private final ReservationRepository reservationRepository;

    private final SeanceCoachRepository seanceCoachRepository;

    private final ClientRepository clientRepository;

    private final TerrainRepository terrainRepository;

    private final CoachRepository coachRepository;

    public EvaluationResponse creerEvaluation(
            EvaluationRequest request
    ) {

        Client client =
                getClientConnecte();

        validerEvaluationRequest(request);

        if (request.reservationId() != null) {

            return evaluerReservation(
                    request,
                    client
            );
        }

        return evaluerSeanceCoach(
                request,
                client
        );
    }

    public List<EvaluationResponse> getEvaluationsTerrain(
            Long terrainId
    ) {

        return evaluationRepository
                .findByTerrainId(terrainId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<EvaluationResponse> getEvaluationsCoach(
            Long coachId
    ) {

        return evaluationRepository
                .findByCoachId(coachId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private EvaluationResponse evaluerReservation(
            EvaluationRequest request,
            Client client
    ) {

        if (evaluationRepository.existsByReservationId(request.reservationId())) {
            throw new BusinessRuleException("Cette réservation a déjà été évaluée");
        }

        Reservation reservation =
                reservationRepository
                        .findById(request.reservationId())
                        .orElseThrow(() -> new EntityNotFoundException("Réservation introuvable"));

        verifierReservationEvaluable(
                reservation,
                client
        );

        Evaluation evaluation =
                Evaluation.builder()
                        .note(request.note())
                        .criteres(request.criteres())
                        .dateEvaluation(LocalDateTime.now())
                        .client(client)
                        .terrain(reservation.getTerrain())
                        .reservation(reservation)
                        .build();

        evaluationRepository.save(evaluation);

        recalculerNoteTerrain(
                reservation.getTerrain().getId()
        );

        return mapToResponse(evaluation);
    }

    private EvaluationResponse evaluerSeanceCoach(
            EvaluationRequest request,
            Client client
    ) {

        if (evaluationRepository.existsBySeanceCoachId(request.seanceCoachId())) {
            throw new BusinessRuleException("Cette séance a déjà été évaluée");
        }

        SeanceCoach seance =
                seanceCoachRepository
                        .findById(request.seanceCoachId())
                        .orElseThrow(() -> new EntityNotFoundException("Séance introuvable"));

        verifierSeanceEvaluable(
                seance,
                client
        );

        Evaluation evaluation =
                Evaluation.builder()
                        .note(request.note())
                        .criteres(request.criteres())
                        .dateEvaluation(LocalDateTime.now())
                        .client(client)
                        .coach(seance.getCoach())
                        .seanceCoach(seance)
                        .build();

        evaluationRepository.save(evaluation);

        recalculerNoteCoach(
                seance.getCoach().getId()
        );

        return mapToResponse(evaluation);
    }

    private void validerEvaluationRequest(
            EvaluationRequest request
    ) {

        if (request.note() == null || request.note() < 1 || request.note() > 5) {
            throw new BusinessRuleException("La note doit être comprise entre 1 et 5");
        }

        if (request.criteres() == null || request.criteres().isEmpty()) {
            throw new BusinessRuleException("Au moins un critère doit être sélectionné");
        }

        if (request.reservationId() != null && request.seanceCoachId() != null) {
            throw new BusinessRuleException("Une évaluation doit cibler soit une réservation, soit une séance coach");
        }

        if (request.reservationId() == null && request.seanceCoachId() == null) {
            throw new BusinessRuleException("Aucune cible à évaluer");
        }
    }

    private void verifierReservationEvaluable(
            Reservation reservation,
            Client client
    ) {

        if (!reservation.getClient().getId().equals(client.getId())) {
            throw new ForbiddenOperationException("Cette réservation n'appartient pas au client connecté");
        }

        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new BusinessRuleException("Seule une réservation confirmée peut être évaluée");
        }

        if (!Boolean.TRUE.equals(reservation.getPaiementEffectue())) {
            throw new BusinessRuleException("La réservation doit être payée avant évaluation");
        }
    }

    private void verifierSeanceEvaluable(
            SeanceCoach seance,
            Client client
    ) {

        if (!seance.getClient().getId().equals(client.getId())) {
            throw new ForbiddenOperationException("Cette séance n'appartient pas au client connecté");
        }

        if (seance.getStatut() != StatutSeance.CONFIRMEE) {
            throw new BusinessRuleException("Seule une séance confirmée peut être évaluée");
        }

        if (!Boolean.TRUE.equals(seance.getPaiementEffectue())) {
            throw new BusinessRuleException("La séance doit être payée avant évaluation");
        }
    }

    private void recalculerNoteTerrain(
            Long terrainId
    ) {

        Terrain terrain =
                terrainRepository
                        .findById(terrainId)
                        .orElseThrow();

        List<Evaluation> evaluations =
                evaluationRepository
                        .findByTerrainId(terrainId);

        double moyenne =
                evaluations.stream()
                        .mapToInt(Evaluation::getNote)
                        .average()
                        .orElse(0.0);

        terrain.setNoteMoyenne(moyenne);

        terrainRepository.save(terrain);
    }

    private void recalculerNoteCoach(
            Long coachId
    ) {

        Coach coach =
                coachRepository
                        .findById(coachId)
                        .orElseThrow();

        List<Evaluation> evaluations =
                evaluationRepository
                        .findByCoachId(coachId);

        double moyenne =
                evaluations.stream()
                        .mapToInt(Evaluation::getNote)
                        .average()
                        .orElse(0.0);

        coach.setNoteMoyenne(moyenne);

        coachRepository.save(coach);
    }

    private Client getClientConnecte() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email =
                authentication.getName();

        return clientRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Client introuvable"
                        )
                );
    }

    private EvaluationResponse mapToResponse(
            Evaluation evaluation
    ) {

        return EvaluationResponse.builder()
                .id(evaluation.getId())
                .note(evaluation.getNote())
                .criteres(evaluation.getCriteres())
                .nomClient(evaluation.getClient().getNom())
                .terrainId(
                        evaluation.getTerrain() != null
                                ? evaluation.getTerrain().getId()
                                : null
                )
                .nomTerrain(
                        evaluation.getTerrain() != null
                                ? evaluation.getTerrain().getNom()
                                : null
                )
                .coachId(
                        evaluation.getCoach() != null
                                ? evaluation.getCoach().getId()
                                : null
                )
                .nomCoach(
                        evaluation.getCoach() != null
                                ? evaluation.getCoach().getNom()
                                : null
                )
                .build();
    }
}
