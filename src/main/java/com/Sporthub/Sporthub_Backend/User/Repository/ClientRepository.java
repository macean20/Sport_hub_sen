package com.Sporthub.Sporthub_Backend.User.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Sporthub.Sporthub_Backend.User.Data.Client;

public interface ClientRepository
        extends JpaRepository<Client, Long> {

    Optional<Client> findByEmail(String email);
}