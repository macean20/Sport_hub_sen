package com.Sporthub.Sporthub_Backend.Reservation.Service;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Disponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteRepository;
import com.Sporthub.Sporthub_Backend.Reservation.DTO.ReservationRequest;
import com.Sporthub.Sporthub_Backend.Reservation.DTO.ReservationResponse;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.Sporthub.Sporthub_Backend.User.Repository.ClientRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.Sporthub.Sporthub_Backend.common.BaseServiceTest;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - ReservationService")
class ReservationServiceTest extends BaseServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private TerrainRepository terrainRepository;
    @Mock private DisponibiliteRepository disponibiliteRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private GestionnaireTerrainRepository gestionnaireRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Client client;
    private Terrain terrain;
    private Disponibilite disponibilite;
    private ReservationRequest request;

    private static final LocalDate DATE = LocalDate.of(2025, 8, 15); // Vendredi
    private static final LocalTime HEURE_DEBUT = LocalTime.of(10, 0);
    private static final LocalTime HEURE_FIN = LocalTime.of(12, 0);

    @BeforeEach
    void setUp() {
        client = Client.builder()
                .nom("Durand").prenom("Alice")
                .email("alice@test.com")
                .role(Role.CLIENT)
                .build();
        client.setId(1L);

        terrain = Terrain.builder()
                .nom("Terrain Foot")
                .localisation("Paris")
                .type(TypeTerrain.FOOT)
                .prixHeure(40.0)
                .noteMoyenne(4.0)
                .build();
        terrain.setId(1L);

        disponibilite = Disponibilite.builder()
                .jourSemaine("FRIDAY")
                .heureDebut(LocalTime.of(8, 0))
                .heureFin(LocalTime.of(22, 0))
                .dateDebut(LocalDate.of(2025, 1, 1))
                .dateFin(LocalDate.of(2025, 12, 31))
                .statut(StatutDisponibilite.DISPONIBLE)
                .terrain(terrain)
                .build();
        disponibilite.setId(1L);

        request = new ReservationRequest(1L, DATE, HEURE_DEBUT, HEURE_FIN);
    }

    // ─── RESERVER ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("reserver avec créneau valide → retourne ReservationResponse")
    void reserver_crenauValide_retourneResponse() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(disponibiliteRepository
                .findByTerrainIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(reservationRepository
                .existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), any(), any(), any()))
                .thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.reserver(request);

        assertThat(response).isNotNull();
        assertThat(response.statut()).isEqualTo(StatutReservation.EN_ATTENTE);
        assertThat(response.montantTotal()).isEqualTo(80.0); // 2h × 40€
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    @DisplayName("reserver heure fin avant heure debut → lève RuntimeException")
    void reserver_heureInvalide_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));

        ReservationRequest requestInvalide = new ReservationRequest(
                1L, DATE, LocalTime.of(14, 0), LocalTime.of(10, 0)
        );

        assertThatThrownBy(() -> reservationService.reserver(requestInvalide))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("heure de fin doit être après");
    }

    @Test
    @DisplayName("reserver aucune disponibilité → lève RuntimeException")
    void reserver_aucuneDisponibilite_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(disponibiliteRepository
                .findByTerrainIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.reserver(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Aucune disponibilité");
    }

    @Test
    @DisplayName("reserver créneau déjà réservé → lève RuntimeException")
    void reserver_conflit_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(disponibiliteRepository
                .findByTerrainIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(reservationRepository
                .existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), any(), any(), any()))
                .thenReturn(true);

        assertThatThrownBy(() -> reservationService.reserver(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("déjà réservé");
    }

    @Test
    @DisplayName("reserver client introuvable → lève RuntimeException")
    void reserver_clientIntrouvable_leveException() {
        mockSecurityContext("inconnu@test.com");
        when(clientRepository.findByEmail("inconnu@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.reserver(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Client introuvable");
    }

    @Test
    @DisplayName("reserver terrain inexistant → lève RuntimeException")
    void reserver_terrainIntrouvable_leveException() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(terrainRepository.findById(99L)).thenReturn(Optional.empty());

        ReservationRequest badRequest = new ReservationRequest(99L, DATE, HEURE_DEBUT, HEURE_FIN);

        assertThatThrownBy(() -> reservationService.reserver(badRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Terrain introuvable");
    }

    // ─── CALCUL MONTANT ──────────────────────────────────────────────────────

    @Test
    @DisplayName("reserver 3h à 40€/h → montant total 120€")
    void reserver_calcul_montant_correct() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(disponibiliteRepository
                .findByTerrainIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(reservationRepository
                .existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), any(), any(), any()))
                .thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationRequest req3h = new ReservationRequest(
                1L, DATE, LocalTime.of(9, 0), LocalTime.of(12, 0)
        );

        ReservationResponse response = reservationService.reserver(req3h);

        assertThat(response.montantTotal()).isEqualTo(120.0);
    }

    // ─── MES RESERVATIONS ────────────────────────────────────────────────────

    @Test
    @DisplayName("mesReservations → retourne liste des réservations du client")
    void mesReservations_retourneListe() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));

        Reservation reservation = buildReservation();
        when(reservationRepository.findByClient(client)).thenReturn(List.of(reservation));

        List<ReservationResponse> result = reservationService.mesReservations();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).statut()).isEqualTo(StatutReservation.EN_ATTENTE);
    }

    @Test
    @DisplayName("mesReservations client sans réservations → retourne liste vide")
    void mesReservations_sansReservation_retourneListeVide() {
        mockSecurityContext("alice@test.com");
        when(clientRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(client));
        when(reservationRepository.findByClient(client)).thenReturn(List.of());

        List<ReservationResponse> result = reservationService.mesReservations();

        assertThat(result).isEmpty();
    }

    // ─── ACCEPTER / REFUSER ──────────────────────────────────────────────────

    @Test
    @DisplayName("accepter réservation → statut devient CONFIRMEE")
    void accepter_reservation_statutConfirmee() {
        GestionnaireTerrain gestionnaire = GestionnaireTerrain.builder()
                .email("gest@test.com").nom("Gest").prenom("Terrain").role(Role.GESTIONNAIRE).build();
        gestionnaire.setId(10L);
        terrain.setGestionnaire(gestionnaire);

        Reservation reservation = buildReservation();
        mockSecurityContext("gest@test.com");
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(gestionnaireRepository.findByEmail("gest@test.com")).thenReturn(Optional.of(gestionnaire));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservationResponse response = reservationService.accepter(1L);

        assertThat(response.statut()).isEqualTo(StatutReservation.CONFIRMEE);
    }

    @Test
    @DisplayName("refuser réservation → statut devient REFUSEE")
    void refuser_reservation_statutRefusee() {
        GestionnaireTerrain gestionnaire = GestionnaireTerrain.builder()
                .email("gest@test.com").nom("Gest").prenom("Terrain").role(Role.GESTIONNAIRE).build();
        gestionnaire.setId(10L);
        terrain.setGestionnaire(gestionnaire);

        Reservation reservation = buildReservation();
        mockSecurityContext("gest@test.com");
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(gestionnaireRepository.findByEmail("gest@test.com")).thenReturn(Optional.of(gestionnaire));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservationResponse response = reservationService.refuser(1L);

        assertThat(response.statut()).isEqualTo(StatutReservation.REFUSEE);
    }

    @Test
    @DisplayName("accepter réservation introuvable → lève RuntimeException")
    void accepter_reservationIntrouvable_leveException() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.accepter(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Réservation introuvable");
    }

    // ─── VERIFIER DISPONIBILITE ──────────────────────────────────────────────

    @Test
    @DisplayName("verifierDisponibilite créneau libre → retourne true")
    void verifierDisponibilite_creneauLibre_retourneTrue() {
        when(disponibiliteRepository
                .findByTerrainIdAndJourSemaineAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(reservationRepository
                .existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), any(), any(), any()))
                .thenReturn(false);

        Boolean result = reservationService.verifierDisponibilite(1L, DATE, HEURE_DEBUT, HEURE_FIN);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("verifierDisponibilite créneau occupé → retourne false")
    void verifierDisponibilite_creneauOccupe_retourneFalse() {
        when(disponibiliteRepository
                .findByTerrainIdAndJourSemaineAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any()))
                .thenReturn(Optional.of(disponibilite));
        when(reservationRepository
                .existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), any(), any(), any()))
                .thenReturn(true);

        Boolean result = reservationService.verifierDisponibilite(1L, DATE, HEURE_DEBUT, HEURE_FIN);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("verifierDisponibilite heure invalide → retourne false")
    void verifierDisponibilite_heureInvalide_retourneFalse() {
        Boolean result = reservationService.verifierDisponibilite(
                1L, DATE, LocalTime.of(14, 0), LocalTime.of(10, 0)
        );

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("verifierDisponibilite aucune dispo → retourne false")
    void verifierDisponibilite_aucuneDispo_retourneFalse() {
        when(disponibiliteRepository
                .findByTerrainIdAndJourSemaineAndHeureDebutLessThanEqualAndHeureFinGreaterThanEqual(
                        anyLong(), anyString(), any(), any()))
                .thenReturn(Optional.empty());

        Boolean result = reservationService.verifierDisponibilite(1L, DATE, HEURE_DEBUT, HEURE_FIN);

        assertThat(result).isFalse();
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private Reservation buildReservation() {
        Reservation r = Reservation.builder()
                .dateReservation(DATE)
                .heureDebut(HEURE_DEBUT)
                .heureFin(HEURE_FIN)
                .montantTotal(80.0)
                .statut(StatutReservation.EN_ATTENTE)
                .client(client)
                .terrain(terrain)
                .disponibilite(disponibilite)
                .paiementEffectue(false)
                .build();
        r.setId(1L);
        return r;
    }
}
