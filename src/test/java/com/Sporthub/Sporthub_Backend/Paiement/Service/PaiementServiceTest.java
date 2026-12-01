package com.Sporthub.Sporthub_Backend.Paiement.Service;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.MethodePaiement;
import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.StatutPaiement;
import com.Sporthub.Sporthub_Backend.Paiement.Data.Paiement;
import com.Sporthub.Sporthub_Backend.Paiement.Dto.PaiementRequest;
import com.Sporthub.Sporthub_Backend.Paiement.Dto.PaiementResponse;
import com.Sporthub.Sporthub_Backend.Paiement.Repository.PaiementRepository;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - PaiementService")
class PaiementServiceTest {

    @Mock private PaiementRepository paiementRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private SeanceCoachRepository seanceCoachRepository;
    @Mock private PayDunyaService payDunyaService;
    @Mock private CoachRepository coachRepository;
    @Mock private GestionnaireTerrainRepository gestionnaireTerrainRepository;

    @InjectMocks
    private PaiementService paiementService;

    private Reservation reservation;
    private SeanceCoach seanceCoach;
    private Paiement paiement;

    @BeforeEach
    void setUp() {
        Client client = Client.builder()
                .nom("Diouf").prenom("Lamine")
                .email("lamine@test.com")
                .role(Role.CLIENT)
                .build();
        client.setId(1L);

        Terrain terrain = Terrain.builder()
                .nom("Terrain Sud").localisation("Abidjan")
                .prixHeure(35.0).noteMoyenne(4.0)
                .build();
        terrain.setId(1L);

        reservation = Reservation.builder()
                .statut(StatutReservation.CONFIRMEE)
                .montantTotal(70.0)
                .paiementEffectue(false)
                .client(client)
                .terrain(terrain)
                .build();
        reservation.setId(1L);

        Coach coach = Coach.builder()
                .nom("Traoré").prenom("Moussa")
                .email("moussa@test.com")
                .tarif(50.0).noteMoyenne(0.0)
                .role(Role.COACH)
                .build();
        coach.setId(2L);

        seanceCoach = SeanceCoach.builder()
                .statut(StatutSeance.CONFIRMEE)
                .montant(100.0)
                .paiementEffectue(false)
                .client(client)
                .coach(coach)
                .build();
        seanceCoach.setId(1L);

        paiement = Paiement.builder()
                .montant(70.0)
                .transactionId("uuid-1234")
                .paymentUrl("https://paydunya.com/checkout/uuid-1234")
                .datePaiement(LocalDateTime.now())
                .methode(MethodePaiement.WAVE)
                .statut(StatutPaiement.EN_ATTENTE)
                .reservation(reservation)
                .build();
        paiement.setId(1L);
    }

    // ─── PAYER RESERVATION ───────────────────────────────────────────────────

    @Test
    @DisplayName("payer une réservation confirmée → crée paiement en attente")
    void payer_reservation_creePaiementEnAttente() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(paiementRepository.findFirstByReservationIdAndStatutIn(anyLong(), anyList()))
                .thenReturn(Optional.empty());
        when(payDunyaService.createInvoice(anyString(), anyDouble(), anyString()))
                .thenReturn("https://paydunya.com/checkout/token123");
        when(paiementRepository.save(any(Paiement.class))).thenAnswer(inv -> {
            Paiement p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        PaiementRequest request = new PaiementRequest(1L, null, MethodePaiement.WAVE);

        PaiementResponse response = paiementService.payer(request);

        assertThat(response).isNotNull();
        assertThat(response.statut()).isEqualTo(StatutPaiement.EN_ATTENTE);
        assertThat(response.montant()).isEqualTo(70.0);
        assertThat(response.paymentUrl()).isNotNull();
        verify(paiementRepository).save(any(Paiement.class));
    }

    @Test
    @DisplayName("payer une réservation non confirmée → lève RuntimeException")
    void payer_reservationNonConfirmee_leveException() {
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        PaiementRequest request = new PaiementRequest(1L, null, MethodePaiement.WAVE);

        assertThatThrownBy(() -> paiementService.payer(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("confirmée avant paiement");
    }

    // ─── PAYER SEANCE ────────────────────────────────────────────────────────

    @Test
    @DisplayName("payer une séance confirmée → crée paiement en attente")
    void payer_seanceConfirmee_creePaiementEnAttente() {
        when(seanceCoachRepository.findById(1L)).thenReturn(Optional.of(seanceCoach));
        when(paiementRepository.findFirstBySeanceCoachIdAndStatutIn(anyLong(), anyList()))
                .thenReturn(Optional.empty());
        when(payDunyaService.createInvoice(anyString(), anyDouble(), anyString()))
                .thenReturn("https://paydunya.com/checkout/token456");
        when(paiementRepository.save(any(Paiement.class))).thenAnswer(inv -> {
            Paiement p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        PaiementRequest request = new PaiementRequest(null, 1L, MethodePaiement.ORANGE_MONEY);

        PaiementResponse response = paiementService.payer(request);

        assertThat(response).isNotNull();
        assertThat(response.statut()).isEqualTo(StatutPaiement.EN_ATTENTE);
        assertThat(response.montant()).isEqualTo(100.0);
    }

    @Test
    @DisplayName("payer séance non confirmée → lève RuntimeException")
    void payer_seanceNonConfirmee_leveException() {
        seanceCoach.setStatut(StatutSeance.EN_ATTENTE);
        when(seanceCoachRepository.findById(1L)).thenReturn(Optional.of(seanceCoach));

        PaiementRequest request = new PaiementRequest(null, 1L, MethodePaiement.WAVE);

        assertThatThrownBy(() -> paiementService.payer(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("confirmée avant paiement");
    }

    @Test
    @DisplayName("payer sans aucun service → lève RuntimeException")
    void payer_sansService_leveException() {
        PaiementRequest request = new PaiementRequest(null, null, MethodePaiement.WAVE);

        assertThatThrownBy(() -> paiementService.payer(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Aucun service");
    }

    // ─── PAIEMENT DEJA EN COURS ──────────────────────────────────────────────

    @Test
    @DisplayName("payer réservation avec paiement déjà en attente → retourne paiement existant")
    void payer_paiementExistantEnAttente_retournePaiementExistant() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(paiementRepository.findFirstByReservationIdAndStatutIn(anyLong(), anyList()))
                .thenReturn(Optional.of(paiement));

        PaiementRequest request = new PaiementRequest(1L, null, MethodePaiement.WAVE);

        PaiementResponse response = paiementService.payer(request);

        assertThat(response.transactionId()).isEqualTo("uuid-1234");
        verify(payDunyaService, never()).createInvoice(any(), any(), any());
        verify(paiementRepository, never()).save(any());
    }

    // ─── VALIDER PAIEMENT ────────────────────────────────────────────────────

    @Test
    @DisplayName("validerPaiement → statut SUCCES et réservation marquée payée")
    void validerPaiement_reservation_succes() {
        when(paiementRepository.findByTransactionId("uuid-1234")).thenReturn(Optional.of(paiement));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paiementRepository.save(any(Paiement.class))).thenAnswer(inv -> inv.getArgument(0));

        paiementService.validerPaiement("uuid-1234");

        assertThat(paiement.getStatut()).isEqualTo(StatutPaiement.SUCCES);
        assertThat(reservation.getPaiementEffectue()).isTrue();
        verify(reservationRepository).save(reservation);
        verify(paiementRepository).save(paiement);
    }

    @Test
    @DisplayName("validerPaiement transaction introuvable → lève RuntimeException")
    void validerPaiement_transactionIntrouvable_leveException() {
        when(paiementRepository.findByTransactionId("bad-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paiementService.validerPaiement("bad-id"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Paiement introuvable");
    }

    // ─── SIMULER PAIEMENT ────────────────────────────────────────────────────

    @Test
    @DisplayName("simulerPaiement succès → statut SUCCES")
    void simulerPaiement_success_statutSucces() {
        when(paiementRepository.findByTransactionId("uuid-1234"))
                .thenReturn(Optional.of(paiement))
                .thenReturn(Optional.of(paiement));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(paiementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PaiementResponse response = paiementService.simulerPaiement("uuid-1234", true);

        assertThat(response.statut()).isEqualTo(StatutPaiement.SUCCES);
    }

    @Test
    @DisplayName("simulerPaiement échec → statut ECHEC")
    void simulerPaiement_echec_statutEchec() {
        when(paiementRepository.findByTransactionId("uuid-1234")).thenReturn(Optional.of(paiement));
        when(paiementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PaiementResponse response = paiementService.simulerPaiement("uuid-1234", false);

        assertThat(response.statut()).isEqualTo(StatutPaiement.ECHEC);
    }
}
