package com.Sporthub.Sporthub_Backend.Admin.DTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardAdminResponse {

    private Long totalUsers;

    private Long totalClients;

    private Long totalCoachs;

    private Long totalGestionnaires;

    private Long totalTerrains;

    private Long totalReservations;

    private Long totalSeances;
}
