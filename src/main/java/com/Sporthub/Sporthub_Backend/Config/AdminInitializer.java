package com.Sporthub.Sporthub_Backend.Config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.Sporthub.Sporthub_Backend.Admin.Data.Admin;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AdminInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner createAdmin() {

        return args -> {

            if (userRepository.findByEmail("lawanifadil8@gmail.com").isEmpty()) {

                Admin admin = Admin.builder()
                        .nom("Fadil")
                        .prenom("Lawani")
                        .email("lawanifadil8@gmail.com")
                        .telephone("77 123 45 67")
                        .motDePasse(
                                passwordEncoder.encode("Admin123@")
                        )
                        .role(Role.ADMIN)
                        .matricule("ADM001")
                        .build();

                userRepository.save(admin);

                System.out.println("ADMIN CREE");
            }
        };
    }
}