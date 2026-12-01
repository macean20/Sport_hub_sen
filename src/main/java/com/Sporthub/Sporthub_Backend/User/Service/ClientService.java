package com.Sporthub.Sporthub_Backend.User.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Dto.ClientResponse;
import com.Sporthub.Sporthub_Backend.User.Dto.ClientUpdateRequest;
import com.Sporthub.Sporthub_Backend.User.Repository.ClientRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientResponse monProfil() {

        return mapToResponse(getClientConnecte());
    }

    public ClientResponse modifierMonProfil(
            ClientUpdateRequest request
    ) {

        Client client =
                getClientConnecte();

        client.setNom(request.nom());
        client.setPrenom(request.prenom());
        client.setTelephone(request.telephone());
        client.setAdresse(request.adresse());
        client.setVille(request.ville());

        return mapToResponse(
                clientRepository.save(client)
        );
    }

    private Client getClientConnecte() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email =
                authentication.getName();

        return clientRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Client introuvable"
                        )
                );
    }

    private ClientResponse mapToResponse(
            Client client
    ) {

        return ClientResponse.builder()
                .id(client.getId())
                .nom(client.getNom())
                .prenom(client.getPrenom())
                .email(client.getEmail())
                .telephone(client.getTelephone())
                .adresse(client.getAdresse())
                .ville(client.getVille())
                .build();
    }
}
