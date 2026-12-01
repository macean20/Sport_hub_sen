package com.Sporthub.Sporthub_Backend.Admin.Service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminEvaluationResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminPaiementResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminReservationResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminSeanceCoachResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminUserResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.DashboardAdminResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.GestionnaireDetailsResponse;
import com.Sporthub.Sporthub_Backend.Evaluation.Data.Evaluation;
import com.Sporthub.Sporthub_Backend.Evaluation.Repository.EvaluationRepository;
import com.Sporthub.Sporthub_Backend.Paiement.Data.Paiement;
import com.Sporthub.Sporthub_Backend.Paiement.Repository.PaiementRepository;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;
import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.Sporthub.Sporthub_Backend.User.Data.User;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    private final TerrainRepository terrainRepository;

    private final ReservationRepository reservationRepository;

    private final SeanceCoachRepository seanceRepository;

    private final GestionnaireTerrainRepository gestionnaireRepository;

    private final PaiementRepository paiementRepository;

    private final EvaluationRepository evaluationRepository;

    @Override
    public DashboardAdminResponse dashboard() {

        return DashboardAdminResponse.builder()
                .totalUsers(userRepository.count())
                .totalClients(userRepository.countByRole(Role.CLIENT))
                .totalCoachs(userRepository.countByRole(Role.COACH))
                .totalGestionnaires(userRepository.countByRole(Role.GESTIONNAIRE))
                .totalTerrains(terrainRepository.count())
                .totalReservations(reservationRepository.count())
                .totalSeances(seanceRepository.count())
                .build();
    }

    @Override
    public PageResponse<AdminUserResponse> getAllUsers(
            int page,
            int size
    ) {

        Pageable pageable =
                PageRequest.of(page, size);

        return PageResponse.fromPage(
                userRepository
                        .findAll(pageable)
                        .map(this::mapUser)
        );
    }

    @Override
    public AdminUserResponse getUser(
            Long id
    ) {

        return mapUser(getUserEntity(id));
    }

    @Override
    public AdminUserResponse activateUser(
            Long id
    ) {

        User user = getUserEntity(id);
        user.setActif(true);

        return mapUser(userRepository.save(user));
    }

    @Override
    public AdminUserResponse deactivateUser(
            Long id
    ) {

        User user = getUserEntity(id);
        user.setActif(false);

        return mapUser(userRepository.save(user));
    }

    @Override
    public void deleteUser(
            Long id
    ) {

        userRepository.deleteById(id);
    }

    @Override
    public AdminUserResponse changeRole(
            Long id,
            Role role
    ) {

        User user = getUserEntity(id);
        user.setRole(role);

        return mapUser(userRepository.save(user));
    }

    @Override
    public List<AdminUserResponse> searchUser(
            String keyword
    ) {

        return userRepository
                .findByNomContainingIgnoreCase(keyword)
                .stream()
                .map(this::mapUser)
                .toList();
    }

    @Override
    public List<GestionnaireTerrain> getAllGestionnaires() {

        return gestionnaireRepository.findAll();
    }

    @Override
    public GestionnaireTerrain validerGestionnaire(
            Long id
    ) {

        GestionnaireTerrain gestionnaire =
                gestionnaireRepository
                        .findById(id)
                        .orElseThrow();

        gestionnaire.setValide(true);

        return gestionnaireRepository.save(gestionnaire);
    }

    @Override
    public void deleteGestionnaire(
            Long id
    ) {

        GestionnaireTerrain gestionnaire =
                gestionnaireRepository
                        .findById(id)
                        .orElseThrow();

        gestionnaire.setActif(false);

        gestionnaireRepository.save(gestionnaire);
    }

    @Override
    public GestionnaireDetailsResponse getTerrainsGestionnaire(
            Long id
    ) {

        GestionnaireTerrain gestionnaire =
                gestionnaireRepository
                        .findById(id)
                        .orElseThrow();

        List<Terrain> terrains =
                terrainRepository.findByGestionnaireId(id);

        return GestionnaireDetailsResponse
                .builder()
                .id(gestionnaire.getId())
                .nom(gestionnaire.getNom())
                .prenom(gestionnaire.getPrenom())
                .email(gestionnaire.getEmail())
                .telephone(gestionnaire.getTelephone())
                .valide(gestionnaire.getValide())
                .terrains(terrains)
                .build();
    }

    @Override
    public PageResponse<AdminReservationResponse> getReservations(
            int page,
            int size
    ) {

        return PageResponse.fromPage(
                reservationRepository
                        .findAll(PageRequest.of(page, size))
                        .map(this::mapReservation)
        );
    }

    @Override
    public AdminReservationResponse getReservation(
            Long id
    ) {

        return mapReservation(
                reservationRepository
                        .findById(id)
                        .orElseThrow()
        );
    }

    @Override
    public PageResponse<AdminSeanceCoachResponse> getSeances(
            int page,
            int size
    ) {

        return PageResponse.fromPage(
                seanceRepository
                        .findAll(PageRequest.of(page, size))
                        .map(this::mapSeance)
        );
    }

    @Override
    public AdminSeanceCoachResponse getSeance(
            Long id
    ) {

        return mapSeance(
                seanceRepository
                        .findById(id)
                        .orElseThrow()
        );
    }

    @Override
    public PageResponse<AdminPaiementResponse> getPaiements(
            int page,
            int size
    ) {

        return PageResponse.fromPage(
                paiementRepository
                        .findAll(PageRequest.of(page, size))
                        .map(this::mapPaiement)
        );
    }

    @Override
    public AdminPaiementResponse getPaiement(
            Long id
    ) {

        return mapPaiement(
                paiementRepository
                        .findById(id)
                        .orElseThrow()
        );
    }

    @Override
    public PageResponse<AdminEvaluationResponse> getEvaluations(
            int page,
            int size
    ) {

        return PageResponse.fromPage(
                evaluationRepository
                        .findAll(PageRequest.of(page, size))
                        .map(this::mapEvaluation)
        );
    }

    @Override
    public AdminEvaluationResponse getEvaluation(
            Long id
    ) {

        return mapEvaluation(
                evaluationRepository
                        .findById(id)
                        .orElseThrow()
        );
    }

    private User getUserEntity(
            Long id
    ) {

        return userRepository
                .findById(id)
                .orElseThrow();
    }

    private AdminUserResponse mapUser(
            User user
    ) {

        return AdminUserResponse.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .role(user.getRole())
                .actif(user.getActif())
                .build();
    }

    private AdminReservationResponse mapReservation(
            Reservation reservation
    ) {

        Terrain terrain =
                reservation.getTerrain();

        GestionnaireTerrain gestionnaire =
                terrain != null ? terrain.getGestionnaire() : null;

        return AdminReservationResponse.builder()
                .id(reservation.getId())
                .dateReservation(reservation.getDateReservation())
                .heureDebut(reservation.getHeureDebut())
                .heureFin(reservation.getHeureFin())
                .montantTotal(reservation.getMontantTotal())
                .statut(reservation.getStatut())
                .paiementEffectue(reservation.getPaiementEffectue())
                .clientId(reservation.getClient() != null ? reservation.getClient().getId() : null)
                .clientNom(reservation.getClient() != null ? nomComplet(reservation.getClient()) : null)
                .clientEmail(reservation.getClient() != null ? reservation.getClient().getEmail() : null)
                .terrainId(terrain != null ? terrain.getId() : null)
                .terrainNom(terrain != null ? terrain.getNom() : null)
                .terrainLocalisation(terrain != null ? terrain.getLocalisation() : null)
                .gestionnaireId(gestionnaire != null ? gestionnaire.getId() : null)
                .gestionnaireNom(gestionnaire != null ? nomComplet(gestionnaire) : null)
                .gestionnaireEmail(gestionnaire != null ? gestionnaire.getEmail() : null)
                .build();
    }

    private AdminSeanceCoachResponse mapSeance(
            SeanceCoach seance
    ) {

        return AdminSeanceCoachResponse.builder()
                .id(seance.getId())
                .dateSeance(seance.getDateSeance())
                .heureDebut(seance.getHeureDebut())
                .heureFin(seance.getHeureFin())
                .montant(seance.getMontant())
                .statut(seance.getStatut())
                .paiementEffectue(seance.getPaiementEffectue())
                .clientId(seance.getClient() != null ? seance.getClient().getId() : null)
                .clientNom(seance.getClient() != null ? nomComplet(seance.getClient()) : null)
                .clientEmail(seance.getClient() != null ? seance.getClient().getEmail() : null)
                .coachId(seance.getCoach() != null ? seance.getCoach().getId() : null)
                .coachNom(seance.getCoach() != null ? nomComplet(seance.getCoach()) : null)
                .coachEmail(seance.getCoach() != null ? seance.getCoach().getEmail() : null)
                .build();
    }

    private AdminPaiementResponse mapPaiement(
            Paiement paiement
    ) {

        Reservation reservation =
                paiement.getReservation();

        SeanceCoach seance =
                paiement.getSeanceCoach();

        User client =
                reservation != null
                        ? reservation.getClient()
                        : seance != null ? seance.getClient() : null;

        User prestataire =
                reservation != null && reservation.getTerrain() != null
                        ? reservation.getTerrain().getGestionnaire()
                        : seance != null ? seance.getCoach() : null;

        return AdminPaiementResponse.builder()
                .id(paiement.getId())
                .montant(paiement.getMontant())
                .transactionId(paiement.getTransactionId())
                .paymentUrl(paiement.getPaymentUrl())
                .datePaiement(paiement.getDatePaiement())
                .methode(paiement.getMethode())
                .statut(paiement.getStatut())
                .reservationId(reservation != null ? reservation.getId() : null)
                .seanceCoachId(seance != null ? seance.getId() : null)
                .clientId(client != null ? client.getId() : null)
                .clientNom(client != null ? nomComplet(client) : null)
                .clientEmail(client != null ? client.getEmail() : null)
                .prestataireId(prestataire != null ? prestataire.getId() : null)
                .prestataireNom(prestataire != null ? nomComplet(prestataire) : null)
                .typeService(reservation != null ? "RESERVATION_TERRAIN" : "SEANCE_COACH")
                .build();
    }

    private AdminEvaluationResponse mapEvaluation(
            Evaluation evaluation
    ) {

        return AdminEvaluationResponse.builder()
                .id(evaluation.getId())
                .note(evaluation.getNote())
                .criteres(evaluation.getCriteres())
                .dateEvaluation(evaluation.getDateEvaluation())
                .clientId(evaluation.getClient() != null ? evaluation.getClient().getId() : null)
                .clientNom(evaluation.getClient() != null ? nomComplet(evaluation.getClient()) : null)
                .clientEmail(evaluation.getClient() != null ? evaluation.getClient().getEmail() : null)
                .terrainId(evaluation.getTerrain() != null ? evaluation.getTerrain().getId() : null)
                .terrainNom(evaluation.getTerrain() != null ? evaluation.getTerrain().getNom() : null)
                .coachId(evaluation.getCoach() != null ? evaluation.getCoach().getId() : null)
                .coachNom(evaluation.getCoach() != null ? nomComplet(evaluation.getCoach()) : null)
                .reservationId(evaluation.getReservation() != null ? evaluation.getReservation().getId() : null)
                .seanceCoachId(evaluation.getSeanceCoach() != null ? evaluation.getSeanceCoach().getId() : null)
                .build();
    }

    private String nomComplet(
            User user
    ) {

        return user.getNom() + " " + user.getPrenom();
    }
}
