package com.Sporthub.Sporthub_Backend.SeanceCoach.Service;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.DisponibiliteCoach;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteCoachRepository;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Dto.SeanceCoachRequest;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Dto.SeanceCoachResponse;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;
import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - SeanceCoachService")
class SeanceCoachServiceTest extends BaseServiceTest {

    @Mock private SeanceCoachRepository seanceCoachRepository;
    @Mock private DisponibiliteCoachRepository disponibiliteCoachRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private CoachRepository coachRepository;

    @InjectMocks
    private SeanceCoachService seanceCoachService;

    private Client client;
    private Coach coach;
    private DisponibiliteCoach disponibilite;
    private SeanceCoachRequest request;

    private static final LocalDate DATE_SEANCE = LocalDate.of(2025, 8, 15);
    private static final LocalTime HEURE_DEBUT = LocalTime.of(10, 0);
    private static final LocalTime HEURE_FIN = LocalTime.of(11, 0);

    @BeforeEach
    void setUp() {
        client = Client.builder()
                .nom("Durand").prenom("Alice")
                .email("alice@test.com")
                .role(Role.CLIENT)
                .build();
        client.setId(1L);

        coach = Coach.builder()
                .nom("Mbaye").prenom("Sekou")
                .email("sekou@test.com")
                .tarif(60.0)
                .role(Role.COACH)
                .build();
        coach.setId(2L);

        disponibilite = DisponibiliteCoach.builder()
                .jourSemaine("FRIDAY")
                .heureDebut(LocalTime.of(8, 0))
                .heureFin(LocalTime.of(20, 0))
                .dateDebut(LocalDate.of(2025, 1, 1))
                .dateFin(LocalDate.of(2025, 12, 31))
                .statut(StatutDisponibilite.DISPONIBLE)
                .coach(coach)
                .build();
        disponibilite.setId(1L);

        request = new SeanceCoachRequest(2L, DATE_SEANCE, HEURE_DEBUT, HEURE_FIN);
    }

    // ─── RESERVER ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("reserver séance valide → retourne SeanceCoachResponse")
    void reserver_seanceValide_retourneResponse() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(coachRepository.findById(2L)).thenReturn(Optional.of(coach));
        when(disponibiliteCoachRepository
                .findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(seanceCoachRepository
                .existsByCoachIdAndDateSeanceAndHeureDebutLessThanAndHeureFinGreaterThanAndStatutNot(
                        anyLong(), any(), any(), any(), any()))
                .thenReturn(false);
        when(seanceCoachRepository.save(any(SeanceCoach.class))).thenAnswer(inv -> {
            SeanceCoach s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        SeanceCoachResponse response = seanceCoachService.reserver(request);

        assertThat(response).isNotNull();
        assertThat(response.statut()).isEqualTo(StatutSeance.EN_ATTENTE);
        assertThat(response.montant()).isEqualTo(60.0); // 1h × 60€
        assertThat(response.paiementEffectue()).isFalse();
        verify(seanceCoachRepository).save(any(SeanceCoach.class));
    }

    @Test
    @DisplayName("reserver heure de fin avant début → lève RuntimeException")
    void reserver_heureInvalide_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(coachRepository.findById(2L)).thenReturn(Optional.of(coach));

        SeanceCoachRequest requestInvalide = new SeanceCoachRequest(
                2L, DATE_SEANCE, LocalTime.of(14, 0), LocalTime.of(10, 0)
        );

        assertThatThrownBy(() -> seanceCoachService.reserver(requestInvalide))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("heure de fin");
    }

    @Test
    @DisplayName("reserver coach indisponible → lève RuntimeException")
    void reserver_coachIndisponible_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(coachRepository.findById(2L)).thenReturn(Optional.of(coach));
        when(disponibiliteCoachRepository
                .findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> seanceCoachService.reserver(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("indisponible");
    }

    @Test
    @DisplayName("reserver coach introuvable → lève RuntimeException")
    void reserver_coachIntrouvable_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(coachRepository.findById(99L)).thenReturn(Optional.empty());

        SeanceCoachRequest badReq = new SeanceCoachRequest(99L, DATE_SEANCE, HEURE_DEBUT, HEURE_FIN);

        assertThatThrownBy(() -> seanceCoachService.reserver(badReq))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Coach introuvable");
    }

    @Test
    @DisplayName("reserver créneau déjà occupé → lève RuntimeException")
    void reserver_dejaReserve_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(coachRepository.findById(2L)).thenReturn(Optional.of(coach));
        when(disponibiliteCoachRepository
                .findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(seanceCoachRepository
                .existsByCoachIdAndDateSeanceAndHeureDebutLessThanAndHeureFinGreaterThanAndStatutNot(
                        anyLong(), any(), any(), any(), any()))
                .thenReturn(true);

        assertThatThrownBy(() -> seanceCoachService.reserver(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("réservé");
    }

    // ─── CALCUL MONTANT ──────────────────────────────────────────────────────

    @Test
    @DisplayName("reserver 2h à 60€/h → montant total 120€")
    void reserver_calculMontant_correct() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(coachRepository.findById(2L)).thenReturn(Optional.of(coach));
        when(disponibiliteCoachRepository
                .findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(seanceCoachRepository
                .existsByCoachIdAndDateSeanceAndHeureDebutLessThanAndHeureFinGreaterThanAndStatutNot(
                        anyLong(), any(), any(), any(), any()))
                .thenReturn(false);
        when(seanceCoachRepository.save(any())).thenAnswer(inv -> {
            SeanceCoach s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        SeanceCoachRequest req2h = new SeanceCoachRequest(
                2L, DATE_SEANCE, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        SeanceCoachResponse response = seanceCoachService.reserver(req2h);

        assertThat(response.montant()).isEqualTo(120.0);
    }

    // ─── ACCEPTER / REFUSER ──────────────────────────────────────────────────

    @Test
    @DisplayName("accepter séance → statut devient CONFIRMEE")
    void accepter_seance_statutConfirmee() {
        mockSecurityContext("sekou@test.com");
        when(coachRepository.findByEmail("sekou@test.com")).thenReturn(Optional.of(coach));
        SeanceCoach seance = buildSeance();
        when(seanceCoachRepository.findByIdAndCoach(1L, coach)).thenReturn(Optional.of(seance));
        when(seanceCoachRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SeanceCoachResponse response = seanceCoachService.accepter(1L);

        assertThat(response.statut()).isEqualTo(StatutSeance.CONFIRMEE);
    }

    @Test
    @DisplayName("refuser séance → statut devient REFUSEE")
    void refuser_seance_statutRefusee() {
        mockSecurityContext("sekou@test.com");
        when(coachRepository.findByEmail("sekou@test.com")).thenReturn(Optional.of(coach));
        SeanceCoach seance = buildSeance();
        when(seanceCoachRepository.findByIdAndCoach(1L, coach)).thenReturn(Optional.of(seance));
        when(seanceCoachRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SeanceCoachResponse response = seanceCoachService.refuser(1L);

        assertThat(response.statut()).isEqualTo(StatutSeance.REFUSEE);
    }

    @Test
    @DisplayName("accepter séance introuvable → lève RuntimeException")
    void accepter_seanceIntrouvable_leveException() {
        mockSecurityContext("sekou@test.com");
        when(coachRepository.findByEmail("sekou@test.com")).thenReturn(Optional.of(coach));
        when(seanceCoachRepository.findByIdAndCoach(99L, coach)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> seanceCoachService.accepter(99L))
                .isInstanceOf(RuntimeException.class);
    }

    // ─── MES SEANCES ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("mesSeances client → retourne PageResponse")
    void mesSeances_client_retournePageResponse() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        SeanceCoach seance = buildSeance();
        Page<SeanceCoach> page = new PageImpl<>(List.of(seance), PageRequest.of(0, 10), 1);
        when(seanceCoachRepository.findByClient(eq(client), any())).thenReturn(page);

        PageResponse<SeanceCoachResponse> result = seanceCoachService.mesSeances(0, 10);

        assertThat(result.content()).hasSize(1);
    }

    // ─── VERIFIER DISPONIBILITE ──────────────────────────────────────────────

    @Test
    @DisplayName("verifierDisponibilite créneau libre → retourne true")
    void verifierDisponibilite_creneauLibre_retourneTrue() {
        when(disponibiliteCoachRepository
                .findByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(seanceCoachRepository
                .existsByCoachIdAndDateSeanceAndHeureDebutLessThanAndHeureFinGreaterThanAndStatutNot(
                        anyLong(), any(), any(), any(), any()))
                .thenReturn(false);

        Boolean result = seanceCoachService.verifierDisponibilite(2L, DATE_SEANCE, HEURE_DEBUT, HEURE_FIN);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("verifierDisponibilite heure invalide → retourne false")
    void verifierDisponibilite_heureInvalide_retourneFalse() {
        Boolean result = seanceCoachService.verifierDisponibilite(
                2L, DATE_SEANCE, LocalTime.of(14, 0), LocalTime.of(10, 0)
        );

        assertThat(result).isFalse();
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private SeanceCoach buildSeance() {
        SeanceCoach s = SeanceCoach.builder()
                .dateSeance(DATE_SEANCE)
                .heureDebut(HEURE_DEBUT)
                .heureFin(HEURE_FIN)
                .montant(60.0)
                .statut(StatutSeance.EN_ATTENTE)
                .paiementEffectue(false)
                .client(client)
                .coach(coach)
                .disponibiliteCoach(disponibilite)
                .build();
        s.setId(1L);
        return s;
    }
}
