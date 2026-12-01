package com.Sporthub.Sporthub_Backend.Disponibilite.Data;
import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "disponibilites")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Disponibilite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private String jourSemaine;

    private LocalTime heureDebut;

    private LocalTime heureFin;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    private StatutDisponibilite statut;


    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "terrain_id")
    

    private Terrain terrain;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "coach_id")
    private Coach coach;

}