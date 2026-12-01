package com.Sporthub.Sporthub_Backend.Admin.Controller;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminEvaluationResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminPaiementResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminReservationResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminSeanceCoachResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.AdminUserResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.DashboardAdminResponse;
import com.Sporthub.Sporthub_Backend.Admin.DTO.GestionnaireDetailsResponse;
import com.Sporthub.Sporthub_Backend.Admin.Service.AdminService;
import com.Sporthub.Sporthub_Backend.Shared.Response.PageResponse;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public DashboardAdminResponse dashboard() {

        return adminService.dashboard();
    }

    @GetMapping("/users")
    public PageResponse<AdminUserResponse> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        return adminService.getAllUsers(page, size);
    }

    @GetMapping("/users/{id}")
    public AdminUserResponse getUser(
            @PathVariable Long id
    ) {

        return adminService.getUser(id);
    }

    @GetMapping("/users/search")
    public List<AdminUserResponse> searchUser(
            @RequestParam String keyword
    ) {

        return adminService.searchUser(keyword);
    }

    @PutMapping("/users/{id}/activate")
    public AdminUserResponse activate(
            @PathVariable Long id
    ) {

        return adminService.activateUser(id);
    }

    @PutMapping("/users/{id}/deactivate")
    public AdminUserResponse deactivate(
            @PathVariable Long id
    ) {

        return adminService.deactivateUser(id);
    }

    @PutMapping("/users/{id}/role")
    public AdminUserResponse changeRole(
            @PathVariable Long id,
            @RequestParam Role role
    ) {

        return adminService.changeRole(id, role);
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(
            @PathVariable Long id
    ) {

        adminService.deleteUser(id);
    }

    @GetMapping("/gestionnaires")
public List<GestionnaireTerrain> getGestionnaires() {

    return adminService.getAllGestionnaires();
}


@PutMapping("/gestionnaires/{id}/valider")
public GestionnaireTerrain validerGestionnaire(
        @PathVariable Long id
) {

    return adminService.validerGestionnaire(id);
}



@GetMapping("/gestionnaires/{id}/terrains")
public GestionnaireDetailsResponse getTerrainsGestionnaire(
        @PathVariable Long id
) {

    return adminService.getTerrainsGestionnaire(id);
}
@DeleteMapping("/gestionnaires/{id}")
public void deleteGestionnaire(
        @PathVariable Long id
) {

    adminService.deleteGestionnaire(id);
}

@GetMapping("/reservations")
public PageResponse<AdminReservationResponse> getReservations(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {

    return adminService.getReservations(page, size);
}

@GetMapping("/reservations/{id}")
public AdminReservationResponse getReservation(
        @PathVariable Long id
) {

    return adminService.getReservation(id);
}

@GetMapping("/seances")
public PageResponse<AdminSeanceCoachResponse> getSeances(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {

    return adminService.getSeances(page, size);
}

@GetMapping("/seances/{id}")
public AdminSeanceCoachResponse getSeance(
        @PathVariable Long id
) {

    return adminService.getSeance(id);
}

@GetMapping("/paiements")
public PageResponse<AdminPaiementResponse> getPaiements(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {

    return adminService.getPaiements(page, size);
}

@GetMapping("/paiements/{id}")
public AdminPaiementResponse getPaiement(
        @PathVariable Long id
) {

    return adminService.getPaiement(id);
}

@GetMapping("/evaluations")
public PageResponse<AdminEvaluationResponse> getEvaluations(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {

    return adminService.getEvaluations(page, size);
}

@GetMapping("/evaluations/{id}")
public AdminEvaluationResponse getEvaluation(
        @PathVariable Long id
) {

    return adminService.getEvaluation(id);
}

}
