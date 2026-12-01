package com.Sporthub.Sporthub_Backend.User.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.Shared.Util.GeoUtils;

import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;

import com.Sporthub.Sporthub_Backend.User.Dto.CoachResponse;
import com.Sporthub.Sporthub_Backend.User.Dto.CoachUpdateRequest;

import com.Sporthub.Sporthub_Backend.User.Repository.CoachRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class CoachService {

    private final CoachRepository coachRepository;

    // ───────────────── TOUS LES COACHS ─────────────────

    public PageResponse<CoachResponse> getAllCoachs(
            int page,
            int size,
            String nom
    ) {

        Pageable pageable = PageRequest.of(page, size);

        if (nom != null && !nom.isBlank()) {

            return PageResponse.fromPage(
                    coachRepository
                            .searchByNomAndRole(
                                    nom,
                                    Role.COACH,
                                    pageable
                            )
                            .map(this::mapToResponse)
            );
        }

        return PageResponse.fromPage(
                coachRepository.findByRole(Role.COACH, pageable)
                        .map(this::mapToResponse)
        );
    }
    // ───────────────── COACH PAR ID ─────────────────
    public CoachResponse getCoachById(
        Long id
) {

    Coach coach =

            coachRepository
                    .findByIdAndRole(
                            id,
                            Role.COACH
                    )

                    .orElseThrow(() ->

                            new RuntimeException(
                                    "Coach introuvable"
                            )
                    );

    return mapToResponse(
            coach
    );
}

    // ───────────────── PROFIL COACH CONNECTE ─────────────────

    public CoachResponse monProfil() {

        return mapToResponse(getCoachConnecte());
    }

    // ───────────────── PROXIMITE ─────────────────

    public List<CoachResponse> getCoachsByProximite(
            double lat, double lng, double rayonKm
    ) {
        return coachRepository.findByRole(Role.COACH)
                .stream()
                .filter(c -> c.getLatitude() != null && c.getLongitude() != null)
                .map(c -> {
                    double dist = GeoUtils.distanceKm(lat, lng, c.getLatitude(), c.getLongitude());
                    return mapToResponse(c, dist);
                })
                .filter(r -> r.distanceKm() <= rayonKm)
                .sorted(Comparator.comparingDouble(CoachResponse::distanceKm))
                .collect(Collectors.toList());
    }

    // ───────────────── MODIFIER PROFIL ─────────────────

    public CoachResponse modifierMonProfil(
            CoachUpdateRequest request
    ) {

        Coach coach = getCoachConnecte();

        coach.setDescription(request.description());
        coach.setExperience(request.experience());
        coach.setTarif(request.tarif());
        coach.setAdresseSalle(request.adresseSalle());
        coach.setImageUrl(request.imageUrl());

        return mapToResponse(
                coachRepository.save(coach)
        );
    }

    private Coach getCoachConnecte() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        return coachRepository
                .findByEmailAndRole(
                        email,
                        Role.COACH
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Coach introuvable"
                        )
                );
    }

    // ───────────────── DTO ─────────────────

    private CoachResponse mapToResponse(Coach coach) {
        return mapToResponse(coach, null);
    }

    private CoachResponse mapToResponse(Coach coach, Double distanceKm) {

        return CoachResponse.builder()

                .id(coach.getId())
                .nom(coach.getNom())
                .prenom(coach.getPrenom())
                .email(coach.getEmail())
                .telephone(coach.getTelephone())
                .description(coach.getDescription())
                .experience(coach.getExperience())
                .tarif(coach.getTarif())
                .adresseSalle(coach.getAdresseSalle())
                .latitude(coach.getLatitude())
                .longitude(coach.getLongitude())
                .noteMoyenne(coach.getNoteMoyenne())
                .imageUrl(coach.getImageUrl())
                .distanceKm(distanceKm)
                .build();
    }
}
