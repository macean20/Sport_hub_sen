package com.Sporthub.Sporthub_Backend.Terrain.DTO;

import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class TerrainResponse {

    private Long id;

    private String nom;

    private String localisation;

    private Double latitude;

    private Double longitude;

    private Double distanceKm;

    private TypeTerrain type;

    private Double prixHeure;

    private String description;
    
    private String imageUrl;

    private String statut;

    private Long gestionnaireId;

    private String gestionnaireNom;

    private String gestionnaireEmail;

    private double noteMoyenne;
}
