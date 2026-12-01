package com.Sporthub.Sporthub_Backend.Paiement.Data;

import java.time.LocalDateTime;

import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.MethodePaiement;
import com.Sporthub.Sporthub_Backend.Paiement.Data.Enum.StatutPaiement;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "paiements")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private Double montant;

    private String transactionId;

    private String paymentUrl;

    private LocalDateTime datePaiement;

    @Enumerated(EnumType.STRING)

    private MethodePaiement methode;

    @Enumerated(EnumType.STRING)

    private StatutPaiement statut;

    // ───────────────── RELATION ─────────────────

    @OneToOne

    @JoinColumn(name = "reservation_id")

    private Reservation reservation;

    @ManyToOne

    @JoinColumn(name = "seance_coach_id")

    private SeanceCoach seanceCoach;
}