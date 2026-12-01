package com.Sporthub.Sporthub_Backend.Terrain.Data;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "terrain_photos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerrainPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2000)
    private String url;

    @Column(length = 500)
    private String publicId;

    private boolean isPrimary = false;

    @ManyToOne
    @JoinColumn(name = "terrain_id")
    private com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain terrain;
}
