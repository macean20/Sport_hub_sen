package com.Sporthub.Sporthub_Backend.User.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Sporthub.Sporthub_Backend.User.Dto.ClientResponse;
import com.Sporthub.Sporthub_Backend.User.Dto.ClientUpdateRequest;
import com.Sporthub.Sporthub_Backend.User.Service.ClientService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientResponse> monProfil() {

        return ResponseEntity.ok(
                clientService.monProfil()
        );
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientResponse> modifierMonProfil(
            @RequestBody ClientUpdateRequest request
    ) {

        return ResponseEntity.ok(
                clientService.modifierMonProfil(request)
        );
    }
}
