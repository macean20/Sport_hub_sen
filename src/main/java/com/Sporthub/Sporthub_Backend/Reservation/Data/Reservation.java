package com.Sporthub.Sporthub_Backend.Reservation.Data;

import java.time.LocalDate;
import java.time.LocalTime;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.Disponibilite;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Enum.StatutReservation;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "reservations")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private LocalDate dateReservation;

    private LocalTime heureDebut;

    private LocalTime heureFin;

    private Double montantTotal;

    @Enumerated(EnumType.STRING)

    private StatutReservation statut;

    // ───────────────── CLIENT ─────────────────
    @JsonIgnore

    @ManyToOne

    @JoinColumn(name = "client_id")

    private Client client;

    // ───────────────── TERRAIN ─────────────────
    @JsonIgnore

    @ManyToOne

    @JoinColumn(name = "terrain_id")

    private Terrain terrain;

    // ───────────────── DISPONIBILITE ─────────────────
    @JsonIgnore

    @ManyToOne

    @JoinColumn(name = "disponibilite_id")

    private Disponibilite disponibilite;

    // ───────────────── PAIEMENT ─────────────────
    private Boolean paiementEffectue;
}