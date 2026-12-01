package com.Sporthub.Sporthub_Backend.Notification.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Notification.Dto.NotificationResponse;
import com.Sporthub.Sporthub_Backend.Reservation.Data.Reservation;
import com.Sporthub.Sporthub_Backend.Reservation.Repository.ReservationRepository;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Data.SeanceCoach;
import com.Sporthub.Sporthub_Backend.SeanceCoach.Repository.SeanceCoachRepository;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.Sporthub.Sporthub_Backend.User.Data.User;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.ClientRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.GestionnaireTerrainRepository;
import com.Sporthub.Sporthub_Backend.User.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserRepository userRepository;

    private final ClientRepository clientRepository;

    private final CoachRepository coachRepository;

    private final GestionnaireTerrainRepository gestionnaireRepository;

    private final ReservationRepository reservationRepository;

    private final SeanceCoachRepository seanceCoachRepository;

    public List<NotificationResponse> mesNotifications() {

        User user =
                getUserConnecte();

        if (user.getRole() == Role.CLIENT) {

            Client client =
                    clientRepository
                            .findByEmail(user.getEmail())
                            .orElseThrow();

            return Stream.concat(
                            reservationRepository.findByClient(client)
                                    .stream()
                                    .map(this::notificationReservationClient),
                            seanceCoachRepository.findByClient(client)
                                    .stream()
                                    .map(this::notificationSeanceClient)
                    )
                    .sorted(Comparator.comparing(NotificationResponse::dateCreation).reversed())
                    .toList();
        }

        if (user.getRole() == Role.COACH) {

            Coach coach =
                    coachRepository
                            .findByEmail(user.getEmail())
                            .orElseThrow();

            return seanceCoachRepository.findByCoach(coach)
                    .stream()
                    .map(this::notificationSeanceCoach)
                    .sorted(Comparator.comparing(NotificationResponse::dateCreation).reversed())
                    .toList();
        }

        if (user.getRole() == Role.GESTIONNAIRE) {

            GestionnaireTerrain gestionnaire =
                    gestionnaireRepository
                            .findByEmail(user.getEmail())
                            .orElseThrow();

            return reservationRepository.findByTerrainGestionnaire(gestionnaire)
                    .stream()
                    .map(this::notificationReservationGestionnaire)
                    .sorted(Comparator.comparing(NotificationResponse::dateCreation).reversed())
                    .toList();
        }

        return List.of();
    }

    private NotificationResponse notificationReservationClient(
            Reservation reservation
    ) {

        return NotificationResponse.builder()
                .id("RESERVATION-" + reservation.getId())
                .type("RESERVATION")
                .titre("Reservation terrain")
                .message("Votre reservation est " + reservation.getStatut())
                .sourceType("RESERVATION")
                .sourceId(reservation.getId())
                .statut(reservation.getStatut().name())
                .dateCreation(reservation.getDateReservation().atTime(reservation.getHeureDebut()))
                .lu(false)
                .build();
    }

    private NotificationResponse notificationSeanceClient(
            SeanceCoach seance
    ) {

        return NotificationResponse.builder()
                .id("SEANCE-" + seance.getId())
                .type("SEANCE_COACH")
                .titre("Seance coach")
                .message("Votre seance coach est " + seance.getStatut())
                .sourceType("SEANCE_COACH")
                .sourceId(seance.getId())
                .statut(seance.getStatut().name())
                .dateCreation(seance.getDateSeance().atTime(seance.getHeureDebut()))
                .lu(false)
                .build();
    }

    private NotificationResponse notificationSeanceCoach(
            SeanceCoach seance
    ) {

        return NotificationResponse.builder()
                .id("COACH-SEANCE-" + seance.getId())
                .type("SEANCE_COACH")
                .titre("Demande de seance")
                .message("Seance avec " + seance.getClient().getNom() + " : " + seance.getStatut())
                .sourceType("SEANCE_COACH")
                .sourceId(seance.getId())
                .statut(seance.getStatut().name())
                .dateCreation(seance.getDateSeance().atTime(seance.getHeureDebut()))
                .lu(false)
                .build();
    }

    private NotificationResponse notificationReservationGestionnaire(
            Reservation reservation
    ) {

        return NotificationResponse.builder()
                .id("GESTIONNAIRE-RESERVATION-" + reservation.getId())
                .type("RESERVATION")
                .titre("Reservation terrain")
                .message("Reservation de " + reservation.getClient().getNom() + " : " + reservation.getStatut())
                .sourceType("RESERVATION")
                .sourceId(reservation.getId())
                .statut(reservation.getStatut().name())
                .dateCreation(reservation.getDateReservation().atTime(reservation.getHeureDebut()))
                .lu(false)
                .build();
    }

    private User getUserConnecte() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Utilisateur introuvable"
                        )
                );
    }
}
