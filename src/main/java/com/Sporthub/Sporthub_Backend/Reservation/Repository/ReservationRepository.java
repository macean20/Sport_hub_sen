package com.Sporthub.Sporthub_Backend.Reservation.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClient(Client client);

    Optional<Reservation>
    findByTerrainIdAndDateReservationAndHeureDebutAndHeureFin(
            Long terrainId,
            LocalDate dateReservation,
            LocalTime heureDebut,
            LocalTime heureFin
    );

    boolean existsByTerrainIdAndDateReservationAndHeureDebutLessThanAndHeureFinGreaterThan(
        Long terrainId,
        LocalDate dateReservation,
        LocalTime heureFin,
        LocalTime heureDebut
);

List<Reservation> findByTerrainGestionnaire(
        GestionnaireTerrain gestionnaire
);



   
}