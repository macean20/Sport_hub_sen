package com.Sporthub.Sporthub_Backend.Terrain.Controller;

import com.Sporthub.Sporthub_Backend.Terrain.DTO.TerrainPhotoResponse;
import com.Sporthub.Sporthub_Backend.Terrain.Service.TerrainPhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/terrains")
@RequiredArgsConstructor
public class TerrainPhotoController {

    private final TerrainPhotoService photoService;

    @PostMapping("/{id}/photos")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TerrainPhotoResponse> upload(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file
    ) throws IOException {

        var photo = photoService.uploadPhoto(id, file);

        var resp = TerrainPhotoResponse.builder()
                .id(photo.getId())
                .url(photo.getUrl())
                .isPrimary(photo.isPrimary())
                .build();

        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}/photos")
    public ResponseEntity<List<TerrainPhotoResponse>> list(
            @PathVariable Long id
    ) {
        var list = photoService.listForTerrain(id).stream().map(p ->
                TerrainPhotoResponse.builder()
                        .id(p.getId())
                        .url(p.getUrl())
                        .isPrimary(p.isPrimary())
                        .build()
        ).collect(Collectors.toList());

        return ResponseEntity.ok(list);
    }
}
