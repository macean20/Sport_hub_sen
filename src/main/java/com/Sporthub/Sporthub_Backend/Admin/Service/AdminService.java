package com.Sporthub.Sporthub_Backend.Admin.Service;
import com.Sporthub.Sporthub_Backend.Admin.DTO.DashboardAdminResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.GestionnaireDetailsResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminEvaluationResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminPaiementResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminReservationResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminSeanceCoachResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminUserResponse;
import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import java.util.List;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;

public interface AdminService {

    DashboardAdminResponse dashboard();

    PageResponse<AdminUserResponse> getAllUsers(int page, int size);

    AdminUserResponse getUser(Long id);

    List<AdminUserResponse> searchUser(String keyword);

    AdminUserResponse activateUser(Long id);

    AdminUserResponse deactivateUser(Long id);

    void deleteUser(Long id);

    AdminUserResponse changeRole(Long id, Role role);

    List<GestionnaireTerrain> getAllGestionnaires();

GestionnaireTerrain validerGestionnaire(Long id);

void deleteGestionnaire(Long id);

GestionnaireDetailsResponse getTerrainsGestionnaire(Long id);

PageResponse<AdminReservationResponse> getReservations(int page, int size);

AdminReservationResponse getReservation(Long id);

PageResponse<AdminSeanceCoachResponse> getSeances(int page, int size);

AdminSeanceCoachResponse getSeance(Long id);

PageResponse<AdminPaiementResponse> getPaiements(int page, int size);

AdminPaiementResponse getPaiement(Long id);

PageResponse<AdminEvaluationResponse> getEvaluations(int page, int size);

AdminEvaluationResponse getEvaluation(Long id);
}
