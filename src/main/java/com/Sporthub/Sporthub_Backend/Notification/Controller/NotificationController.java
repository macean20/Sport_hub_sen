package com.Sporthub.Sporthub_Backend.Notification.Controller;

import com.Sporthub.Sporthub_Backend.Notification.Dto.NotificationResponse;
import com.Sporthub.Sporthub_Backend.Notification.Service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notifications de l'utilisateur connecté")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    @Operation(summary = "Mes notifications", description = "Retourne les notifications de l'utilisateur connecté (réservations, séances)")
    public ResponseEntity<List<NotificationResponse>> mesNotifications() {
        return ResponseEntity.ok(notificationService.mesNotifications());
    }
}
