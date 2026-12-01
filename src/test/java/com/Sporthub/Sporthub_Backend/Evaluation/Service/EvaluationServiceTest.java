package com.Sporthub.Sporthub_Backend.Evaluation.Service;

import com.Sporthub.Sporthub_Backend.Evaluation.DTO.EvaluationRequest;
import com.Sporthub.Sporthub_Backend.Evaluation.DTO.EvaluationResponse;
import com.Sporthub.Sporthub_Backend.Evaluation.Data.Enum.CritereEvaluation;
import com.Sporthub.Sporthub_Backend.Evaluation.Data.Evaluation;
import com.Sporthub.Sporthub_Backend.Evaluation.Repository.EvaluationRepository;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.ClientRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.Sporthub.Sporthub_Backend.common.BaseServiceTest;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - EvaluationService")
class EvaluationServiceTest extends BaseServiceTest {

    @Mock private EvaluationRepository evaluationRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private SeanceCoachRepository seanceCoachRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private TerrainRepository terrainRepository;
    @Mock private CoachRepository coachRepository;

    @InjectMocks
    private EvaluationService evaluationService;

    private Client client;
    private Coach coach;
    private Terrain terrain;
    private Reservation reservation;
    private SeanceCoach seance;

    @BeforeEach
    void setUp() {
        client = Client.builder()
                .nom("Diallo").prenom("Fatou")
                .email("fatou@test.com")
                .role(Role.CLIENT)
                .build();
        client.setId(1L);

        coach = Coach.builder()
                .nom("Koné").prenom("Ibrahim")
                .email("ibrahim@test.com")
                .tarif(55.0)
                .noteMoyenne(0.0)
                .role(Role.COACH)
                .build();
        coach.setId(2L);

        terrain = Terrain.builder()
                .nom("Terrain Centre")
                .localisation("Dakar")
                .type(TypeTerrain.BASKET)
                .prixHeure(30.0)
                .noteMoyenne(0.0)
                .build();
        terrain.setId(1L);

        reservation = Reservation.builder()
                .statut(StatutReservation.CONFIRMEE)
                .paiementEffectue(true)
                .client(client)
                .terrain(terrain)
                .build();
        reservation.setId(1L);

        seance = SeanceCoach.builder()
                .statut(StatutSeance.CONFIRMEE)
                .paiementEffectue(true)
                .client(client)
                .coach(coach)
                .build();
        seance.setId(1L);
    }

    // ─── CREER EVALUATION TERRAIN ────────────────────────────────────────────

    @Test
    @DisplayName("creerEvaluation pour une réservation → sauvegarde et recalcule note terrain")
    void creerEvaluation_reservation_success() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));
        when(evaluationRepository.existsByReservationId(1L)).thenReturn(false);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(evaluationRepository.save(any(Evaluation.class))).thenAnswer(inv -> {
            Evaluation e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(evaluationRepository.findByTerrainId(1L)).thenReturn(List.of());

        EvaluationRequest request = new EvaluationRequest(
                4,
                List.of(CritereEvaluation.PROPRETE, CritereEvaluation.EQUIPEMENT),
                1L,
                null
        );

        EvaluationResponse response = evaluationService.creerEvaluation(request);

        assertThat(response).isNotNull();
        assertThat(response.note()).isEqualTo(4);
        verify(evaluationRepository).save(any(Evaluation.class));
        verify(terrainRepository).save(terrain);
    }

    @Test
    @DisplayName("creerEvaluation pour une séance coach → sauvegarde et recalcule note coach")
    void creerEvaluation_seanceCoach_success() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));
        when(evaluationRepository.existsBySeanceCoachId(1L)).thenReturn(false);
        when(seanceCoachRepository.findById(1L)).thenReturn(Optional.of(seance));
        when(evaluationRepository.save(any(Evaluation.class))).thenAnswer(inv -> {
            Evaluation e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });
        when(coachRepository.findById(2L)).thenReturn(Optional.of(coach));
        when(evaluationRepository.findByCoachId(2L)).thenReturn(List.of());

        EvaluationRequest request = new EvaluationRequest(
                5,
                List.of(CritereEvaluation.PROFESSIONNALISME, CritereEvaluation.PONCTUALITE),
                null,
                1L
        );

        EvaluationResponse response = evaluationService.creerEvaluation(request);

        assertThat(response).isNotNull();
        assertThat(response.note()).isEqualTo(5);
        verify(evaluationRepository).save(any(Evaluation.class));
        verify(coachRepository).save(coach);
    }

    // ─── VALIDATION NOTE ─────────────────────────────────────────────────────

    @Test
    @DisplayName("creerEvaluation note inférieure à 1 → lève RuntimeException")
    void creerEvaluation_noteInferieure_leveException() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));

        EvaluationRequest request = new EvaluationRequest(
                0,
                List.of(CritereEvaluation.PROPRETE),
                1L,
                null
        );

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("note doit");
    }

    @Test
    @DisplayName("creerEvaluation note supérieure à 5 → lève RuntimeException")
    void creerEvaluation_noteSuperieure_leveException() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));

        EvaluationRequest request = new EvaluationRequest(
                6,
                List.of(CritereEvaluation.PROPRETE),
                1L,
                null
        );

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("note");
    }

    @Test
    @DisplayName("creerEvaluation sans critères → lève RuntimeException")
    void creerEvaluation_sansCriteres_leveException() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));

        EvaluationRequest request = new EvaluationRequest(4, List.of(), 1L, null);

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("crit");
    }

    // ─── DOUBLON ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("creerEvaluation réservation déjà évaluée → lève RuntimeException")
    void creerEvaluation_reservationDejaEvaluee_leveException() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));
        when(evaluationRepository.existsByReservationId(1L)).thenReturn(true);

        EvaluationRequest request = new EvaluationRequest(
                4, List.of(CritereEvaluation.PROPRETE), 1L, null
        );

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("évaluée");
    }

    @Test
    @DisplayName("creerEvaluation séance déjà évaluée → lève RuntimeException")
    void creerEvaluation_seanceDejaEvaluee_leveException() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));
        when(evaluationRepository.existsBySeanceCoachId(1L)).thenReturn(true);

        EvaluationRequest request = new EvaluationRequest(
                4, List.of(CritereEvaluation.PROPRETE), null, 1L
        );

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("évaluée");
    }

    // ─── CIBLES AMBIGUES ────────────────────────────────────────────────────

    @Test
    @DisplayName("creerEvaluation avec reservationId ET seanceCoachId → lève RuntimeException")
    void creerEvaluation_doubleCible_leveException() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));

        EvaluationRequest request = new EvaluationRequest(4, List.of(CritereEvaluation.PROPRETE), 1L, 1L);

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("soit une");
    }

    @Test
    @DisplayName("creerEvaluation sans cible → lève RuntimeException")
    void creerEvaluation_sansCible_leveException() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));

        EvaluationRequest request = new EvaluationRequest(4, List.of(CritereEvaluation.PROPRETE), null, null);

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Aucune cible");
    }

    // ─── RECALCUL NOTE MOYENNE ───────────────────────────────────────────────

    @Test
    @DisplayName("recalcul note terrain avec plusieurs évaluations → moyenne correcte")
    void creerEvaluation_recalculNoteTerrain_moyenneCorrecte() {
        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));
        when(evaluationRepository.existsByReservationId(1L)).thenReturn(false);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(evaluationRepository.save(any(Evaluation.class))).thenAnswer(inv -> {
            Evaluation e = inv.getArgument(0);
            e.setId(1L);
            e.setNote(4);
            return e;
        });
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));

        Evaluation eval1 = Evaluation.builder().note(3).terrain(terrain).client(client).build();
        Evaluation eval2 = Evaluation.builder().note(5).terrain(terrain).client(client).build();
        when(evaluationRepository.findByTerrainId(1L)).thenReturn(List.of(eval1, eval2));

        EvaluationRequest request = new EvaluationRequest(
                4, List.of(CritereEvaluation.PROPRETE), 1L, null
        );

        evaluationService.creerEvaluation(request);

        verify(terrainRepository).save(argThat(t -> t.getNoteMoyenne() == 4.0));
    }

    // ─── GET EVALUATIONS ─────────────────────────────────────────────────────

    @Test
    @DisplayName("getEvaluationsTerrain → retourne liste des évaluations du terrain")
    void getEvaluationsTerrain_retourneListe() {
        Evaluation eval = Evaluation.builder()
                .note(4)
                .client(client)
                .terrain(terrain)
                .build();
        eval.setId(1L);
        when(evaluationRepository.findByTerrainId(1L)).thenReturn(List.of(eval));

        List<EvaluationResponse> result = evaluationService.getEvaluationsTerrain(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).note()).isEqualTo(4);
    }

    @Test
    @DisplayName("getEvaluationsCoach → retourne liste des évaluations du coach")
    void getEvaluationsCoach_retourneListe() {
        Evaluation eval = Evaluation.builder()
                .note(5)
                .client(client)
                .coach(coach)
                .build();
        eval.setId(1L);
        when(evaluationRepository.findByCoachId(2L)).thenReturn(List.of(eval));

        List<EvaluationResponse> result = evaluationService.getEvaluationsCoach(2L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).note()).isEqualTo(5);
    }

    // ─── VERIFICATION APPARTENANCE ───────────────────────────────────────────

    @Test
    @DisplayName("évaluer réservation d'un autre client → lève RuntimeException")
    void creerEvaluation_reservationAutreClient_leveException() {
        Client autreClient = Client.builder()
                .nom("Autre").prenom("Client")
                .email("autre@test.com")
                .role(Role.CLIENT)
                .build();
        autreClient.setId(99L);

        Reservation reservationAutreClient = Reservation.builder()
                .statut(StatutReservation.CONFIRMEE)
                .paiementEffectue(true)
                .client(autreClient)
                .terrain(terrain)
                .build();
        reservationAutreClient.setId(2L);

        mockSecurityContext("fatou@test.com");
        when(clientRepository.findByEmail("fatou@test.com")).thenReturn(Optional.of(client));
        when(evaluationRepository.existsByReservationId(2L)).thenReturn(false);
        when(reservationRepository.findById(2L)).thenReturn(Optional.of(reservationAutreClient));

        EvaluationRequest request = new EvaluationRequest(
                4, List.of(CritereEvaluation.PROPRETE), 2L, null
        );

        assertThatThrownBy(() -> evaluationService.creerEvaluation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("n'appartient pas");
    }

}
