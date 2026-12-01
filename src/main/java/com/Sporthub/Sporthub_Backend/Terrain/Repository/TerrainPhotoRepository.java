package com.Sporthub.Sporthub_Backend.Terrain.Repository;

import com.Sporthub.Sporthub_Backend.Terrain.Data.TerrainPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TerrainPhotoRepository extends JpaRepository<TerrainPhoto, Long> {

    List<TerrainPhoto> findByTerrainId(Long terrainId);

}
