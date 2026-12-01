package com.Sporthub.Sporthub_Backend.User.Repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import java.util.List;

public interface GestionnaireTerrainRepository extends JpaRepository<GestionnaireTerrain, Long> {

    Optional<GestionnaireTerrain> findByEmail(String email);
    List<GestionnaireTerrain> findByValide(Boolean valide);
    
}
