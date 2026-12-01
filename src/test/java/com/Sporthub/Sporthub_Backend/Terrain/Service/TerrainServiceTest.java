package com.Sporthub.Sporthub_Backend.Terrain.Service;

import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityNotFoundException;
import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;
import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainRequest;
import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainResponse;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - TerrainService")
class TerrainServiceTest extends BaseServiceTest {

    @Mock
    private TerrainRepository terrainRepository;

    @Mock
    private GestionnaireTerrainRepository gestionnaireRepository;

    @InjectMocks
    private TerrainService terrainService;

    private GestionnaireTerrain gestionnaire;
    private Terrain terrain;
    private TerrainRequest terrainRequest;

    @BeforeEach
    void setUp() {
        gestionnaire = GestionnaireTerrain.builder()
                .nom("Leroy").prenom("Paul")
                .email("paul@test.com")
                .role(Role.GESTIONNAIRE)
                .valide(true)
                .build();
        gestionnaire = setId(gestionnaire, 1L);

        terrain = Terrain.builder()
                .nom("Terrain Alpha")
                .localisation("Paris 15")
                .type(TypeTerrain.FOOT)
                .prixHeure(50.0)
                .description("Grand terrain")
                .imageUrl("img.jpg")
                .noteMoyenne(4.2)
                .gestionnaire(gestionnaire)
                .build();
        terrain = setTerrainId(terrain, 1L);

        terrainRequest = TerrainRequest.builder()
                .nom("Terrain Alpha")
                .localisation("Paris 15")
                .type(TypeTerrain.FOOT)
                .prixHeure(50.0)
                .description("Grand terrain")
                .imageUrl("img.jpg")
                .noteMoyenne(4.2)
                .build();
    }

    // ─── CREATE ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createTerrain → sauvegarde et retourne TerrainResponse")
    void createTerrain_success() {
        mockSecurityContext("paul@test.com");
        when(gestionnaireRepository.findByEmail("paul@test.com")).thenReturn(Optional.of(gestionnaire));
        when(terrainRepository.save(any(Terrain.class))).thenAnswer(inv -> inv.getArgument(0));

        TerrainResponse response = terrainService.createTerrain(terrainRequest);

        assertThat(response).isNotNull();
        assertThat(response.getNom()).isEqualTo("Terrain Alpha");
        assertThat(response.getLocalisation()).isEqualTo("Paris 15");
        assertThat(response.getType()).isEqualTo(TypeTerrain.FOOT);
        assertThat(response.getPrixHeure()).isEqualTo(50.0);
        verify(terrainRepository).save(any(Terrain.class));
    }

    @Test
    @DisplayName("createTerrain gestionnaire introuvable → lève RuntimeException")
    void createTerrain_gestionnaireIntrouvable_leveException() {
        mockSecurityContext("inconnu@test.com");
        when(gestionnaireRepository.findByEmail("inconnu@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> terrainService.createTerrain(terrainRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Gestionnaire introuvable");
    }

    // ─── GET ALL ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllTerrains → retourne PageResponse paginé")
    void getAllTerrains_retournePageResponse() {
        Page<Terrain> page = new PageImpl<>(List.of(terrain), PageRequest.of(0, 10), 1);
        when(terrainRepository.findAll(any(PageRequest.class))).thenReturn(page);

        PageResponse<TerrainResponse> response = terrainService.getAllTerrains(0, 10);

        assertThat(response).isNotNull();
        assertThat(response.content()).hasSize(1);
        assertThat(response.content().get(0).getNom()).isEqualTo("Terrain Alpha");
        assertThat(response.totalElements()).isEqualTo(1);
    }

    // ─── GET BY ID ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("getTerrainById existant → retourne TerrainResponse")
    void getTerrainById_existant_retourneResponse() {
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));

        TerrainResponse response = terrainService.getTerrainById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getNom()).isEqualTo("Terrain Alpha");
    }

    @Test
    @DisplayName("getTerrainById inexistant → lève EntityNotFoundException")
    void getTerrainById_inexistant_leveException() {
        when(terrainRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> terrainService.getTerrainById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Terrain introuvable");
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateTerrain existant → met à jour et retourne TerrainResponse")
    void updateTerrain_existant_retourneResponseMisAJour() {
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));
        when(terrainRepository.save(any(Terrain.class))).thenAnswer(inv -> inv.getArgument(0));

        TerrainRequest updateRequest = TerrainRequest.builder()
                .nom("Terrain Beta")
                .localisation("Lyon")
                .type(TypeTerrain.TENNIS)
                .prixHeure(60.0)
                .noteMoyenne(3.5)
                .build();

        TerrainResponse response = terrainService.updateTerrain(1L, updateRequest);

        assertThat(response.getNom()).isEqualTo("Terrain Beta");
        assertThat(response.getLocalisation()).isEqualTo("Lyon");
        assertThat(response.getType()).isEqualTo(TypeTerrain.TENNIS);
        verify(terrainRepository).save(any(Terrain.class));
    }

    @Test
    @DisplayName("updateTerrain inexistant → lève EntityNotFoundException")
    void updateTerrain_inexistant_leveException() {
        when(terrainRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> terrainService.updateTerrain(99L, terrainRequest))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteTerrain existant → supprime sans erreur")
    void deleteTerrain_existant_supprime() {
        when(terrainRepository.findById(1L)).thenReturn(Optional.of(terrain));

        terrainService.deleteTerrain(1L);

        verify(terrainRepository).delete(terrain);
    }

    @Test
    @DisplayName("deleteTerrain inexistant → lève EntityNotFoundException")
    void deleteTerrain_inexistant_leveException() {
        when(terrainRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> terrainService.deleteTerrain(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // ─── FILTRES ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getTerrainsByLocalisation → filtre par ville")
    void getTerrainsByLocalisation_retourneListeFiltree() {
        when(terrainRepository.findByLocalisationContainingIgnoreCase("Paris"))
                .thenReturn(List.of(terrain));

        List<TerrainResponse> result = terrainService.getTerrainsByLocalisation("Paris");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLocalisation()).contains("Paris");
    }

    @Test
    @DisplayName("getTerrainsByType FOOT → retourne terrains de type FOOT")
    void getTerrainsByType_foot_retourneTerrainsFoot() {
        when(terrainRepository.findByType(TypeTerrain.FOOT)).thenReturn(List.of(terrain));

        List<TerrainResponse> result = terrainService.getTerrainsByType(TypeTerrain.FOOT);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo(TypeTerrain.FOOT);
    }

    @Test
    @DisplayName("getTerrainsByPrix → filtre par prix max")
    void getTerrainsByPrix_retourneTerrainsMoinsCher() {
        when(terrainRepository.findByPrixHeureLessThanEqual(60.0)).thenReturn(List.of(terrain));

        List<TerrainResponse> result = terrainService.getTerrainsByPrix(60.0);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPrixHeure()).isLessThanOrEqualTo(60.0);
    }

    @Test
    @DisplayName("getTerrainsByLocalisation aucun résultat → retourne liste vide")
    void getTerrainsByLocalisation_aucunResultat_retourneListeVide() {
        when(terrainRepository.findByLocalisationContainingIgnoreCase("Inconnu"))
                .thenReturn(List.of());

        List<TerrainResponse> result = terrainService.getTerrainsByLocalisation("Inconnu");

        assertThat(result).isEmpty();
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private GestionnaireTerrain setId(GestionnaireTerrain g, Long id) {
        g.setId(id);
        return g;
    }

    private Terrain setTerrainId(Terrain t, Long id) {
        t.setId(id);
        return t;
    }
}
