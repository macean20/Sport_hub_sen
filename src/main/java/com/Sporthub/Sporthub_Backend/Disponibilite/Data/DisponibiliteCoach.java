package com.Sporthub.Sporthub_Backend.Disponibilite.Data;

import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Enum.StatutDisponibilite;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "disponibilites_coach")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DisponibiliteCoach {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jourSemaine;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private LocalTime heureDebut;

    private LocalTime heureFin;

    @Enumerated(EnumType.STRING)
    private StatutDisponibilite statut;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "coach_id")
    private Coach coach;
}
