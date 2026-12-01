package com.Sporthub.Sporthub_Backend.Admin.DTO;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GestionnaireDetailsResponse {

    private Long id;

    private String nom;

    private String prenom;

    private String email;

    private String telephone;

    private Boolean valide;

    private List<Terrain> terrains;
}