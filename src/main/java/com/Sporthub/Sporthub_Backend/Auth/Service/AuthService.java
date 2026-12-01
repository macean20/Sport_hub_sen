package com.Sporthub.Sporthub_Backend.Auth.Service;
import com.Sporthub.Sporthub_Backend.Auth.Security.JwtService;
import com.Sporthub.Sporthub_Backend.Auth.Dto.*;
import com.Sporthub.Sporthub_Backend.User.Data.*;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Repository.UserRepository;
import com.Sporthub.Sporthub_Backend.Shared.Exception.EntityExistException;
import com.Sporthub.Sporthub_Backend.Shared.Exception.ForbiddenOperationException;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final AuthenticationManager authenticationManager;


    public AuthResponse register(RegisterRequest request) {
        log.info("Tentative d'inscription : email={}, role={}", request.email(), request.role());
        User user;

        if (userRepository.existsByEmail(request.email())) {
            log.warn("Inscription refusée : email déjà utilisé — {}", request.email());
            throw new EntityExistException("Email déjà utilisé");
        }

        if (userRepository.existsByTelephone(request.telephone())) {
            throw new EntityExistException("Numéro de téléphone déjà utilisé");
        }

        // ───────────────── CLIENT ─────────────────

    if (request.role() == Role.CLIENT) {

    user = Client.builder()

            .nom(request.nom())
            .prenom(request.prenom())
            .email(request.email())
            .telephone(request.telephone())

            .motDePasse(
                    passwordEncoder.encode(
                            request.motDePasse()
                    )
            )

            .role(Role.CLIENT)

            .adresse(
                    request.adresse()
            )

            .ville(
                    request.ville()
            )

            .build();
}

    // ───────────────── COACH ─────────────────

    else if (request.role() == Role.COACH) {

    user = Coach.builder()

            .nom(request.nom())
            .prenom(request.prenom())
            .email(request.email())
            .telephone(request.telephone())

            .motDePasse(
                    passwordEncoder.encode(
                            request.motDePasse()
                    )
            )

            .role(Role.COACH)

            .description(
                    request.description()
            )

            .experience(
                    request.experience()
            )

            .tarif(
                    request.tarif()
            )

            .adresseSalle(
                    request.adresseSalle()
            )

            .noteMoyenne(0.0)

            .imageUrl(
                    request.imageUrl()
            )

            .build();

}
// ───────────────── ADMIN ─────────────────

   else if (request.role() == Role.ADMIN) {
        throw new ForbiddenOperationException("Création d'administrateur interdite");
}
    // ───────────────── GESTIONNAIRE ─────────────────

    else {

        user = GestionnaireTerrain.builder()

                .nom(
                        request.nom()
                )

                .prenom(
                        request.prenom()
                )

                .email(
                        request.email()
                )

                .telephone(
                        request.telephone()
                )

                .motDePasse(

                        passwordEncoder.encode(
                                request.motDePasse()
                        )
                )

                .role(Role.GESTIONNAIRE)

                .build();
    }

    userRepository.save(user);

        String token =
                jwtService.generateToken(user);

        return buildAuthResponse(token, user);
    }


    public AuthResponse login(LoginRequest request) {
        log.info("Tentative de connexion : email={}", request.email());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.motDePasse()
                )
        );

        User user =
                userRepository.findByEmail(request.email())
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Utilisateur introuvable"
                                ));

        String token =
                jwtService.generateToken(user);

        return buildAuthResponse(token, user);
    }


    private AuthResponse buildAuthResponse(
            String token,
            User user
    ) {

        return new AuthResponse(
        token,
        user.getId(),
        user.getNom(),
        user.getPrenom(),
        user.getEmail(),
        user.getRole()
);
    }

}