package com.Sporthub.Sporthub_Backend.Terrain.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerrainPhotoResponse {
    private Long id;
    private String url;
    private boolean isPrimary;
}
