package com.Sporthub.Sporthub_Backend.Terrain.Data;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Disponibilite;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import lombok.*;
import java.util.List;

@Entity
@Table(name = "terrains")


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Terrain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String localisation;

    private Double latitude;

    private Double longitude;

    @Enumerated(EnumType.STRING)
    private TypeTerrain type;

    private Double prixHeure;

   @Builder.Default
private Double noteMoyenne = 0.0;

    @Column(length = 1000)
    private String description;

    @Column(length = 1000)    
    private String imageUrl;

    @OneToMany(mappedBy = "terrain",
        cascade = CascadeType.ALL)
        @JsonIgnore


   

private List<Disponibilite> disponibilites;

@ManyToOne

@JoinColumn(name = "gestionnaire_id")

@JsonIgnore

private GestionnaireTerrain gestionnaire;
}