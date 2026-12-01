package com.Sporthub.Sporthub_Backend.Config;

import com.Sporthub.Sporthub_Backend.Terrain.Data.Terrain;
import com.Sporthub.Sporthub_Backend.Terrain.Data.Enum.TypeTerrain;
import com.Sporthub.Sporthub_Backend.Terrain.Repository.TerrainRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Charge des terrains réels de Dakar au premier démarrage.
 * Ne s'exécute que si la table terrains est vide, donc idempotent.
 * Désactivé sur le profil "prod" pour ne pas polluer la base de production.
 */
@Component
@Profile("!prod")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final TerrainRepository terrainRepository;

    @Override
    public void run(String... args) {
        if (terrainRepository.count() > 0) {
            log.info("DataInitializer : terrains déjà présents — seed ignoré.");
            return;
        }

        log.info("DataInitializer : insertion des terrains de Dakar...");

        List<Terrain> terrains = List.of(

            Terrain.builder()
                .nom("Terrain de foot des Parcelles Assainies")
                .localisation("Parcelles Assainies, Dakar")
                .latitude(14.7743).longitude(-17.4228)
                .type(TypeTerrain.FOOT)
                .prixHeure(15000.0)
                .description("Grand terrain synthétique en plein air, éclairage nocturne disponible. Capacité 11 contre 11. Vestiaires et douches sur place.")
                .imageUrl("https://images.unsplash.com/photo-1556056504-5c7696c4c28d?w=800")
                .noteMoyenne(4.3)
                .build(),

            Terrain.builder()
                .nom("Complexe Sportif de HLM")
                .localisation("HLM Grand Yoff, Dakar")
                .latitude(14.7124).longitude(-17.4463)
                .type(TypeTerrain.FOOT)
                .prixHeure(12000.0)
                .description("Terrain de football à 7 sur gazon naturel entretenu. Idéal pour tournois et matchs amicaux. Parking disponible.")
                .imageUrl("https://images.unsplash.com/photo-1574629810360-7efbbe195018?w=800")
                .noteMoyenne(4.0)
                .build(),

            Terrain.builder()
                .nom("Tennis Club Dial Diop")
                .localisation("Plateau, Dakar")
                .latitude(14.6935).longitude(-17.4395)
                .type(TypeTerrain.TENNIS)
                .prixHeure(8000.0)
                .description("3 courts de tennis en surface dure (béton lissé). Club historique de Dakar fondé en 1965. Location de raquettes disponible.")
                .imageUrl("https://images.unsplash.com/photo-1587280501635-68a0e82cd5ff?w=800")
                .noteMoyenne(4.6)
                .build(),

            Terrain.builder()
                .nom("Terrain de Basket Liberté 6")
                .localisation("Liberté 6, Dakar")
                .latitude(14.7302).longitude(-17.4558)
                .type(TypeTerrain.BASKET)
                .prixHeure(6000.0)
                .description("Terrain de basketball en plein air rénové en 2023. Sol en ciment peint, paniers homologués FIBA. Animé de 8h à 22h.")
                .imageUrl("https://images.unsplash.com/photo-1546519638-68e109498ffc?w=800")
                .noteMoyenne(3.8)
                .build(),

            Terrain.builder()
                .nom("Stade Municipal de Guédiawaye")
                .localisation("Guédiawaye, Dakar")
                .latitude(14.7828).longitude(-17.3894)
                .type(TypeTerrain.FOOT)
                .prixHeure(10000.0)
                .description("Stade de football avec tribune couverte, pelouse naturelle. Idéal pour rencontres officielles et tournois locaux.")
                .imageUrl("https://images.unsplash.com/photo-1553778263-73a83bab9b0c?w=800")
                .noteMoyenne(4.1)
                .build(),

            Terrain.builder()
                .nom("Complexe Sportif de Diamniadio")
                .localisation("Diamniadio, Dakar")
                .latitude(14.7264).longitude(-17.1819)
                .type(TypeTerrain.FOOT)
                .prixHeure(18000.0)
                .description("Infrastructure sportive moderne construite pour les Jeux Olympiques de la Jeunesse 2026. Pelouse synthétique FIFA Pro, vestiaires premium, écran géant.")
                .imageUrl("https://images.unsplash.com/photo-1459865264687-595d652de67e?w=800")
                .noteMoyenne(4.8)
                .build(),

            Terrain.builder()
                .nom("Court de Tennis de l'Amitié")
                .localisation("Almadies, Dakar")
                .latitude(14.7455).longitude(-17.5065)
                .type(TypeTerrain.TENNIS)
                .prixHeure(10000.0)
                .description("Courts en terre battue avec vue sur l'Atlantique. Cadre exceptionnel, coaching disponible sur réservation.")
                .imageUrl("https://images.unsplash.com/photo-1620682482539-8e8f12f04a86?w=800")
                .noteMoyenne(4.5)
                .build(),

            Terrain.builder()
                .nom("Terrain de Basket de Pikine")
                .localisation("Pikine, Dakar")
                .latitude(14.7539).longitude(-17.3994)
                .type(TypeTerrain.BASKET)
                .prixHeure(5000.0)
                .description("Terrain de basketball couvert, capacité d'accueil 200 spectateurs. Parquet homologué, idéal pour compétitions régionales.")
                .imageUrl("https://images.unsplash.com/photo-1504450758481-7338eba7524a?w=800")
                .noteMoyenne(4.2)
                .build()
        );

        terrainRepository.saveAll(terrains);
        log.info("DataInitializer : {} terrains insérés.", terrains.size());
    }
}
