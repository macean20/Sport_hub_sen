package com.Sporthub.Sporthub_Backend.Terrain.Service;

import com.Sporthub.Sporthub_Backend.Shared.Service.CloudinaryService;
import com.Sporthub.Sporthub_Backend.Terrain.Data.TerrainPhoto;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainPhotoRepository;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class TerrainPhotoService {

    private final TerrainPhotoRepository photoRepository;
    private final TerrainRepository terrainRepository;
    private final CloudinaryService cloudinaryService;

    public TerrainPhotoService(
            TerrainPhotoRepository photoRepository,
            TerrainRepository terrainRepository,
            CloudinaryService cloudinaryService
    ) {
        this.photoRepository = photoRepository;
        this.terrainRepository = terrainRepository;
        this.cloudinaryService = cloudinaryService;
    }

    public TerrainPhoto uploadPhoto(Long terrainId, MultipartFile file) throws IOException {

        var terrainOpt = terrainRepository.findById(terrainId);
        if (terrainOpt.isEmpty()) {
            throw new IllegalArgumentException("Terrain not found");
        }

        Map result = cloudinaryService.upload(file, Map.of("folder", "terrains"));

        String url = (String) result.get("secure_url");
        String publicId = (String) result.get("public_id");

        TerrainPhoto photo = TerrainPhoto.builder()
                .url(url)
                .publicId(publicId)
                .terrain(terrainOpt.get())
                .isPrimary(false)
                .build();

        return photoRepository.save(photo);
    }

    public List<TerrainPhoto> listForTerrain(Long terrainId) {
        return photoRepository.findByTerrainId(terrainId);
    }
}
