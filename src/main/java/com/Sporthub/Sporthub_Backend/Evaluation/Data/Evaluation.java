package com.Sporthub.Sporthub_Backend.Evaluation.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.Sporthub.Sporthub_Backend.Evaluation.Data.Enum.CritereEvaluation;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "evaluations")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private Integer note;

    @Builder.Default
    @ElementCollection
    @CollectionTable(
            name = "evaluation_criteres",
            joinColumns = @JoinColumn(name = "evaluation_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "critere")
    private List<CritereEvaluation> criteres = new ArrayList<>();

    private LocalDateTime dateEvaluation;

    // ───────────────── CLIENT ─────────────────

    @ManyToOne

    @JoinColumn(name = "client_id")

    private Client client;

    // ───────────────── TERRAIN ─────────────────

    @ManyToOne

    @JoinColumn(name = "terrain_id")

    private Terrain terrain;

    // ───────────────── COACH ─────────────────

    @ManyToOne

    @JoinColumn(name = "coach_id")

    private Coach coach;

    // ───────────────── RESERVATION ─────────────────

    @OneToOne

    @JoinColumn(name = "reservation_id")

    private Reservation reservation;

    // ───────────────── SEANCE ─────────────────

    @OneToOne

    @JoinColumn(name = "seance_id")

    private SeanceCoach seanceCoach;
}
