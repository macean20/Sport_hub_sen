package com.Sporthub.Sporthub_Backend.User.Data;

import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.experimental.SuperBuilder;

import lombok.*;

import java.util.List;

@Entity
@Table(name = "clients")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder

public class Client extends User {

    private String adresse;

    private String ville;

    @OneToMany(mappedBy = "client")
private List<SeanceCoach> seances;
}