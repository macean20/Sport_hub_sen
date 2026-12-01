package com.Sporthub.Sporthub_Backend.Terrain.DTO;

import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class TerrainRequest {

    @NotBlank
    private String nom;

    @NotBlank
    private String localisation;

    private Double latitude;

    private Double longitude;

    @NotNull
    private TypeTerrain type;

    @NotNull
    private Double prixHeure;

    private String description;
    
    private String imageUrl;

    private Long gestionnaireId;  
    
    private double noteMoyenne;
}