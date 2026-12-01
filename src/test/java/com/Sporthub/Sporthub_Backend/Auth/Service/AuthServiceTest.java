package com.Sporthub.Sporthub_Backend.Auth.Service;

import com.Sporthub.Sporthub_Backend.Auth.Dto.AuthResponse;
import com.Sporthub.Sporthub_Backend.Auth.Dto.LoginRequest;
import com.Sporthub.Sporthub_Backend.Auth.Dto.RegisterRequest;
import com.Sporthub.Sporthub_Backend.Auth.Security.JwtService;
import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import com.Sporthub.Sporthub_Backend.User.Data.GestionnaireTerrain;
import com.Sporthub.Sporthub_Backend.User.Data.User;
import com.Sporthub.Sporthub_Backend.User.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - AuthService")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerClientRequest;
    private RegisterRequest registerCoachRequest;
    private RegisterRequest registerGestionnaireRequest;

    @BeforeEach
    void setUp() {
        registerClientRequest = new RegisterRequest(
                "Dupont", "Jean", "jean@test.com",
                "motdepasse123", "0612345678",
                Role.CLIENT, "10 rue test", "Paris",
                null, null, null, null, null, null
        );

        registerCoachRequest = new RegisterRequest(
                "Martin", "Pierre", "pierre@test.com",
                "motdepasse123", "0687654321",
                Role.COACH, null, null,
                "Coach fitness expérimenté", "5 ans",
                50.0, "Salle Paris 8", "image.jpg", null
        );

        registerGestionnaireRequest = new RegisterRequest(
                "Bernard", "Marie", "marie@test.com",
                "motdepasse123", "0699887766",
                Role.GESTIONNAIRE, null, null,
                null, null, null, null, null, null
        );
    }

    // ─── REGISTER ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("register CLIENT → retourne AuthResponse avec token")
    void register_client_retourneAuthResponse() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByTelephone(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("mock-jwt-token");

        AuthResponse response = authService.register(registerClientRequest);

        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("mock-jwt-token");
        assertThat(response.email()).isEqualTo("jean@test.com");
        assertThat(response.role()).isEqualTo(Role.CLIENT);
        verify(userRepository).save(any(Client.class));
    }

    @Test
    @DisplayName("register COACH → retourne AuthResponse avec tarif et description")
    void register_coach_retourneAuthResponse() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByTelephone(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("mock-jwt-token");

        AuthResponse response = authService.register(registerCoachRequest);

        assertThat(response).isNotNull();
        assertThat(response.role()).isEqualTo(Role.COACH);
        verify(userRepository).save(any(Coach.class));
    }

    @Test
    @DisplayName("register GESTIONNAIRE → retourne AuthResponse")
    void register_gestionnaire_retourneAuthResponse() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByTelephone(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("mock-jwt-token");

        AuthResponse response = authService.register(registerGestionnaireRequest);

        assertThat(response).isNotNull();
        assertThat(response.role()).isEqualTo(Role.GESTIONNAIRE);
        verify(userRepository).save(any(GestionnaireTerrain.class));
    }

    @Test
    @DisplayName("register ADMIN → lève RuntimeException")
    void register_admin_leveException() {
        RegisterRequest adminRequest = new RegisterRequest(
                "Admin", "Super", "admin@test.com",
                "motdepasse123", "0600000000",
                Role.ADMIN, null, null,
                null, null, null, null, null, null
        );
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByTelephone(anyString())).thenReturn(false);

        assertThatThrownBy(() -> authService.register(adminRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Création d'administrateur interdite");
    }

    @Test
    @DisplayName("register email déjà utilisé → lève RuntimeException")
    void register_emailExistant_leveException() {
        when(userRepository.existsByEmail("jean@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerClientRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email déjà utilisé");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register téléphone déjà utilisé → lève RuntimeException")
    void register_telephoneExistant_leveException() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByTelephone("0612345678")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerClientRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Numéro de téléphone déjà utilisé");

        verify(userRepository, never()).save(any());
    }

    // ─── LOGIN ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("login avec credentials valides → retourne AuthResponse avec token")
    void login_credentialsValides_retourneAuthResponse() {
        LoginRequest loginRequest = new LoginRequest("jean@test.com", "motdepasse123");

        Client client = Client.builder()
                .nom("Dupont").prenom("Jean")
                .email("jean@test.com")
                .motDePasse("hashedPassword")
                .role(Role.CLIENT)
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userRepository.findByEmail("jean@test.com")).thenReturn(Optional.of(client));
        when(jwtService.generateToken(any(User.class))).thenReturn("mock-jwt-token");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("mock-jwt-token");
        assertThat(response.email()).isEqualTo("jean@test.com");
    }

    @Test
    @DisplayName("login utilisateur introuvable → lève UsernameNotFoundException")
    void login_utilisateurIntrouvable_leveException() {
        LoginRequest loginRequest = new LoginRequest("inconnu@test.com", "motdepasse");

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail("inconnu@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("register encode correctement le mot de passe")
    void register_encodageMotDePasse() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByTelephone(anyString())).thenReturn(false);
        when(passwordEncoder.encode("motdepasse123")).thenReturn("$2a$10$hashedversion");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any())).thenReturn("token");

        authService.register(registerClientRequest);

        verify(passwordEncoder).encode("motdepasse123");
    }
}
