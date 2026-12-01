package com.Sporthub.Sporthub_Backend.Disponibilite.Services;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Disponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.DisponibiliteCoach;
import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteCoachRequest;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteRequest;
import com.Sporthub.Sporthub_Backend.Disponibilite.Dto.DisponibiliteResponse;
import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteCoachRepository;
import com.Sporthub.Sporthub_Backend.Disponibilite.Repository.DisponibiliteRepository;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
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
@DisplayName("Tests unitaires - DisponibiliteService")
class DisponibiliteServiceTest extends BaseServiceTest {

    @Mock private DisponibiliteRepository disponibiliteRepository;
    @Mock private DisponibiliteCoachRepository disponibiliteCoachRepository;
    @Mock private TerrainRepository terrainRepository;
    @Mock private CoachRepository coachRepository;

    @InjectMocks
    private DisponibiliteService disponibiliteService;

    private Terrain terrain;
    private Coach coach;
    private Disponibilite disponibilite;
    private DisponibiliteCoach disponibiliteCoach;

    private static final LocalDate DATE_DEBUT = LocalDate.of(2025, 9, 1);
    private static final LocalDate DATE_FIN   = LocalDate.of(2025, 12, 31);
    private static final LocalTime H_DEBUT    = LocalTime.of(8, 0);
    private static final LocalTime H_FIN      = LocalTime.of(22, 0);

    @BeforeEach
    void setUp() {
        terrain = Terrain.builder()
                .nom("Terrain Nord").localisation("Lyon")
                .type(TypeTerrain.TENNIS).prixHeure(45.0).noteMoyenne(0.0)
                .build();
        terrain.setId(1L);

        coach = Coach.builder()
                .nom("Sow").prenom("Omar")
                .email("omar@test.com")
                .tarif(55.0).noteMoyenne(0.0)
                .role(Role.COACH)
                .build();
        coach.setId(2L);

        disponibilite = Disponibilite.builder()
                .jourSemaine("MONDAY")
                .heureDebut(H_DEBUT).heureFin(H_FIN)
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .statut(StatutDisponibilite.DISPONIBLE)
                .terrain(terrain)
                .build();
        disponibilite.setId(1L);

        disponibiliteCoach = DisponibiliteCoach.builder()
                .jourSemaine("TUESDAY")
                .heureDebut(LocalTime.of(9, 0)).heureFin(LocalTime.of(18, 0))
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .statut(StatutDisponibilite.DISPONIBLE)
                .coach(coach)
                .build();
        disponibiliteCoach.setId(1L);
    }

    // ─── AJOUTER DISPONIBILITE TERRAIN ───────────────────────────────────────

    @Test
    @DisplayName("ajouterDisponibilite terrain valide → sauvegarde et retourne response")
    void ajouterDisponibilite_terrainValide_success() {
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(disponibiliteRepository
                .existsByTerrainIdAndJourSemaineAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), anyString(), any(), any()))
                .thenReturn(false);
        when(disponibiliteRepository.save(any(Disponibilite.class))).thenAnswer(inv -> {
            Disponibilite d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        DisponibiliteRequest request = DisponibiliteRequest.builder()
                .terrainId(1L).jourSemaine("MONDAY")
                .heureDebut(H_DEBUT).heureFin(H_FIN)
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .build();

        DisponibiliteResponse response = disponibiliteService.ajouterDisponibilite(request);

        assertThat(response).isNotNull();
        assertThat(response.jourSemaine()).isEqualTo("MONDAY");
        assertThat(response.statut()).isEqualTo(StatutDisponibilite.DISPONIBLE);
        verify(disponibiliteRepository).save(any(Disponibilite.class));
    }

    @Test
    @DisplayName("ajouterDisponibilite terrain inexistant → lève RuntimeException")
    void ajouterDisponibilite_terrainIntrouvable_leveException() {
        when(terrainRepository.findById(99L)).thenReturn(Optional.empty());

        DisponibiliteRequest request = DisponibiliteRequest.builder()
                .terrainId(99L).jourSemaine("MONDAY")
                .heureDebut(H_DEBUT).heureFin(H_FIN)
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .build();

        assertThatThrownBy(() -> disponibiliteService.ajouterDisponibilite(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Terrain introuvable");
    }

    @Test
    @DisplayName("ajouterDisponibilite créneau qui chevauche → lève RuntimeException")
    void ajouterDisponibilite_chevauchement_leveException() {
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(disponibiliteRepository
                .existsByTerrainIdAndJourSemaineAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), anyString(), any(), any()))
                .thenReturn(true);

        DisponibiliteRequest request = DisponibiliteRequest.builder()
                .terrainId(1L).jourSemaine("MONDAY")
                .heureDebut(H_DEBUT).heureFin(H_FIN)
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .build();

        assertThatThrownBy(() -> disponibiliteService.ajouterDisponibilite(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("créneau existe déjà");
    }

    // ─── LIRE DISPONIBILITES TERRAIN ─────────────────────────────────────────

    @Test
    @DisplayName("getDisponibilitesTerrain → retourne toutes les disponibilités du terrain")
    void getDisponibilitesTerrain_retourneListe() {
        when(disponibiliteRepository.findByTerrainId(1L)).thenReturn(List.of(disponibilite));

        List<DisponibiliteResponse> result = disponibiliteService.getDisponibilitesTerrain(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).terrainId()).isEqualTo(1L);
        assertThat(result.get(0).statut()).isEqualTo(StatutDisponibilite.DISPONIBLE);
    }

    @Test
    @DisplayName("getDisponibilitesTerrain terrain sans créneaux → liste vide")
    void getDisponibilitesTerrain_aucunCreneau_listeVide() {
        when(disponibiliteRepository.findByTerrainId(99L)).thenReturn(List.of());

        List<DisponibiliteResponse> result = disponibiliteService.getDisponibilitesTerrain(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getDisponibilitesDisponibles → retourne seulement les créneaux DISPONIBLE")
    void getDisponibilitesDisponibles_retourneCreneauxLibres() {
        when(disponibiliteRepository.findByTerrainIdAndStatut(1L, StatutDisponibilite.DISPONIBLE))
                .thenReturn(List.of(disponibilite));

        List<DisponibiliteResponse> result = disponibiliteService.getDisponibilitesDisponibles(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).statut()).isEqualTo(StatutDisponibilite.DISPONIBLE);
    }

    // ─── DISPONIBILITES COACH ────────────────────────────────────────────────

    @Test
    @DisplayName("ajouterDisponibiliteCoach valide → sauvegarde et retourne response")
    void ajouterDisponibiliteCoach_valide_success() {
        mockSecurityContext("omar@test.com");
        when(coachRepository.findByEmail("omar@test.com")).thenReturn(Optional.of(coach));
        when(disponibiliteCoachRepository
                .existsByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(false);
        when(disponibiliteCoachRepository.save(any(DisponibiliteCoach.class))).thenAnswer(inv -> {
            DisponibiliteCoach d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        DisponibiliteCoachRequest request = DisponibiliteCoachRequest.builder()
                .jourSemaine("TUESDAY")
                .heureDebut(LocalTime.of(9, 0)).heureFin(LocalTime.of(18, 0))
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .build();

        DisponibiliteResponse response = disponibiliteService.ajouterDisponibiliteCoach(request);

        assertThat(response).isNotNull();
        assertThat(response.jourSemaine()).isEqualTo("TUESDAY");
        assertThat(response.coachId()).isEqualTo(2L);
        verify(disponibiliteCoachRepository).save(any(DisponibiliteCoach.class));
    }

    @Test
    @DisplayName("ajouterDisponibiliteCoach heure fin avant début → lève RuntimeException")
    void ajouterDisponibiliteCoach_heureInvalide_leveException() {
        mockSecurityContext("omar@test.com");
        when(coachRepository.findByEmail("omar@test.com")).thenReturn(Optional.of(coach));

        DisponibiliteCoachRequest request = DisponibiliteCoachRequest.builder()
                .jourSemaine("TUESDAY")
                .heureDebut(LocalTime.of(18, 0)).heureFin(LocalTime.of(9, 0))
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .build();

        assertThatThrownBy(() -> disponibiliteService.ajouterDisponibiliteCoach(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("heure de fin");
    }

    @Test
    @DisplayName("ajouterDisponibiliteCoach date fin avant début → lève RuntimeException")
    void ajouterDisponibiliteCoach_dateInvalide_leveException() {
        mockSecurityContext("omar@test.com");
        when(coachRepository.findByEmail("omar@test.com")).thenReturn(Optional.of(coach));

        DisponibiliteCoachRequest request = DisponibiliteCoachRequest.builder()
                .jourSemaine("TUESDAY")
                .heureDebut(LocalTime.of(9, 0)).heureFin(LocalTime.of(18, 0))
                .dateDebut(LocalDate.of(2025, 12, 31))
                .dateFin(LocalDate.of(2025, 9, 1))
                .build();

        assertThatThrownBy(() -> disponibiliteService.ajouterDisponibiliteCoach(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("date de fin");
    }

    @Test
    @DisplayName("ajouterDisponibiliteCoach créneau déjà existant → lève RuntimeException")
    void ajouterDisponibiliteCoach_chevauchement_leveException() {
        mockSecurityContext("omar@test.com");
        when(coachRepository.findByEmail("omar@test.com")).thenReturn(Optional.of(coach));
        when(disponibiliteCoachRepository
                .existsByCoachIdAndJourSemaineAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndHeureDebutLessThanAndHeureFinGreaterThan(
                        anyLong(), anyString(), any(), any(), any(), any()))
                .thenReturn(true);

        DisponibiliteCoachRequest request = DisponibiliteCoachRequest.builder()
                .jourSemaine("TUESDAY")
                .heureDebut(LocalTime.of(9, 0)).heureFin(LocalTime.of(18, 0))
                .dateDebut(DATE_DEBUT).dateFin(DATE_FIN)
                .build();

        assertThatThrownBy(() -> disponibiliteService.ajouterDisponibiliteCoach(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("créneau existe déjà");
    }

    @Test
    @DisplayName("getDisponibilitesCoach → retourne disponibilités d'un coach")
    void getDisponibilitesCoach_retourneListe() {
        when(disponibiliteCoachRepository.findByCoachId(2L)).thenReturn(List.of(disponibiliteCoach));

        List<DisponibiliteResponse> result = disponibiliteService.getDisponibilitesCoach(2L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).coachId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("mesDisponibilitesCoach coach connecté → retourne ses disponibilités")
    void mesDisponibilitesCoach_retourneListe() {
        mockSecurityContext("omar@test.com");
        when(coachRepository.findByEmail("omar@test.com")).thenReturn(Optional.of(coach));
        when(disponibiliteCoachRepository.findByCoachId(2L)).thenReturn(List.of(disponibiliteCoach));

        List<DisponibiliteResponse> result = disponibiliteService.mesDisponibilitesCoach();

        assertThat(result).hasSize(1);
    }

    // ─── SUPPRIMER / MODIFIER STATUT ────────────────────────────────────────

    @Test
    @DisplayName("supprimerDisponibilite existante → appel delete")
    void supprimerDisponibilite_existante_supprime() {
        when(disponibiliteRepository.findById(1L)).thenReturn(Optional.of(disponibilite));

        disponibiliteService.supprimerDisponibilite(1L);

        verify(disponibiliteRepository).delete(disponibilite);
    }

    @Test
    @DisplayName("supprimerDisponibilite inexistante → lève RuntimeException")
    void supprimerDisponibilite_inexistante_leveException() {
        when(disponibiliteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> disponibiliteService.supprimerDisponibilite(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Disponibilité introuvable");
    }

    @Test
    @DisplayName("changerStatut → statut mis à jour")
    void changerStatut_metsAJour() {
        when(disponibiliteRepository.findById(1L)).thenReturn(Optional.of(disponibilite));
        when(disponibiliteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DisponibiliteResponse response =
                disponibiliteService.changerStatut(1L, StatutDisponibilite.RESERVE);

        assertThat(response.statut()).isEqualTo(StatutDisponibilite.RESERVE);
        verify(disponibiliteRepository).save(any(Disponibilite.class));
    }

}
