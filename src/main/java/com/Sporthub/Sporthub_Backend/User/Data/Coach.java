package com.Sporthub.Sporthub_Backend.User.Data;

import com.Sporthub.Sporthub_Backend.Disponibilite.Data.DisponibiliteCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.experimental.SuperBuilder;
import lombok.*;
import java.util.List;
import jakarta.persistence.Column;


@Entity
@Table(name = "coachs")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Coach extends User {

    private String description;

    private String experience;
    @Builder.Default
    @Column(nullable = false)
    private Double tarif =0.0;

    private String adresseSalle;

    private Double latitude;

    private Double longitude;

@Builder.Default
private Double noteMoyenne = 0.0;
    private String imageUrl;    

    // ───────────────── DISPONIBILITES ─────────────────

    @JsonIgnore
    @OneToMany(mappedBy = "coach")
    private List<DisponibiliteCoach> disponibilitesCoach;

    // ───────────────── SEANCES ─────────────────

    @JsonIgnore
    @OneToMany(mappedBy = "coach")

    private List<SeanceCoach> seances;
}
