package com.Sporthub.Sporthub_Backend.SeanceCoach.Data;

import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.Enum.StatutSeance;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.DisponibiliteCoach;

import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "seances_coach")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class SeanceCoach {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private LocalDate dateSeance;

    private LocalTime heureDebut;

    private LocalTime heureFin;

    private Double montant;

    @Enumerated(EnumType.STRING)

    private StatutSeance statut;

    // ───────────────── CLIENT ─────────────────

    @ManyToOne
    @JoinColumn(name = "client_id")

    private Client client;

    // ───────────────── COACH ─────────────────

    @ManyToOne
    @JoinColumn(name = "coach_id")

    private Coach coach;

    // ───────────────── DISPONIBILITE ─────────────────

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "disponibilite_coach_id")

    private DisponibiliteCoach disponibiliteCoach;


    // ───────────────── PAIEMENT ─────────────────

    private Boolean paiementEffectue;
}
