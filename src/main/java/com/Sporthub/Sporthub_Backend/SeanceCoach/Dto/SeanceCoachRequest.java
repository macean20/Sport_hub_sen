package com.Sporthub.Sporthub_Backend.SeanceCoach.Dto;
import java.time.LocalDate;
import java.time.LocalTime;

public record SeanceCoachRequest(

        Long coachId,

        LocalDate dateSeance,

        LocalTime heureDebut,

        LocalTime heureFin

) {
}