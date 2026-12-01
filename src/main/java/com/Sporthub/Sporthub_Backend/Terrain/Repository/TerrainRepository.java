package com.Sporthub.Sporthub_Backend.Terrain.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;

public interface TerrainRepository
        extends JpaRepository<Terrain, Long> {

    // ── Versions paginées (utilisées par getAllTerrains et les filtres) ──

    Page<Terrain> findAll(Pageable pageable);

    Page<Terrain> findByLocalisationContainingIgnoreCase(
            String localisation, Pageable pageable
    );

    Page<Terrain> findByType(
            TypeTerrain type, Pageable pageable
    );

    Page<Terrain> findByPrixHeureLessThanEqual(
            Double prix, Pageable pageable
    );

    // ── Versions liste (conservées pour la compatibilité interne) ──

    List<Terrain> findByLocalisationContainingIgnoreCase(
            String localisation
    );

    List<Terrain> findByType(
            TypeTerrain type
    );

    List<Terrain> findByPrixHeureLessThanEqual(
            Double prix
    );

    List<Terrain> findByGestionnaireId(
            Long gestionnaireId
    );

   List<Terrain> findByGestionnaire(
        GestionnaireTerrain gestionnaire
);
}

