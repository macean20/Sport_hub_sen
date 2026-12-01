package com.Sporthub.Sporthub_Backend.User.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.experimental.SuperBuilder;
import lombok.*;


@Entity
@Table(name = "gestionnaires")

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class GestionnaireTerrain extends User {
    @Builder.Default
    private Boolean valide = false;
}