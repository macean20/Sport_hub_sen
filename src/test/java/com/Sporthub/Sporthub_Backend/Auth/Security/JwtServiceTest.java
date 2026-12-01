package com.Sporthub.Sporthub_Backend.Auth.Security;

import com.Sporthub.Sporthub_Backend.User.Data.Client;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - JwtService")
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    private Client userDetails;

    // Clé Base64 de 64 bytes pour HMAC-SHA512
    private static final String TEST_SECRET =
            "dGVzdC1zZWNyZXQta2V5LXBvdXItanVuaXQtdGVzdHMtc3BvcnRodWItYmFja2VuZC0yMDI1";
    private static final long EXPIRATION = 3600000L; // 1h

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", EXPIRATION);

        userDetails = Client.builder()
                .nom("Test").prenom("User")
                .email("test@test.com")
                .motDePasse("hashedPassword")
                .role(Role.CLIENT)
                .build();
        userDetails.setId(1L);
    }

    // ─── GENERATE TOKEN ──────────────────────────────────────────────────────

    @Test
    @DisplayName("generateToken → retourne un token non null et non vide")
    void generateToken_retourneTokenNonVide() {
        String token = jwtService.generateToken(userDetails);

        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    @DisplayName("generateToken → token au format JWT (3 parties séparées par des points)")
    void generateToken_formatJwt() {
        String token = jwtService.generateToken(userDetails);

        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3);
    }

    // ─── EXTRACT USERNAME ─────────────────────────────────────────────────────

    @Test
    @DisplayName("extractUsername → retourne l'email de l'utilisateur")
    void extractUsername_retourneEmail() {
        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertThat(username).isEqualTo("test@test.com");
    }

    // ─── IS TOKEN VALID ───────────────────────────────────────────────────────

    @Test
    @DisplayName("isTokenValid avec token valide → retourne true")
    void isTokenValid_tokenValide_retourneTrue() {
        String token = jwtService.generateToken(userDetails);

        boolean valid = jwtService.isTokenValid(token, userDetails);

        assertThat(valid).isTrue();
    }

    @Test
    @DisplayName("isTokenValid token d'un autre utilisateur → retourne false")
    void isTokenValid_autreUtilisateur_retourneFalse() {
        Client autreUser = Client.builder()
                .nom("Autre").prenom("User")
                .email("autre@test.com")
                .motDePasse("password")
                .role(Role.CLIENT)
                .build();
        autreUser.setId(2L);

        String token = jwtService.generateToken(userDetails);

        boolean valid = jwtService.isTokenValid(token, autreUser);

        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("isTokenValid token expiré → lève ExpiredJwtException")
    void isTokenValid_tokenExpire_leveException() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
        String tokenExpire = jwtService.generateToken(userDetails);

        ReflectionTestUtils.setField(jwtService, "jwtExpiration", EXPIRATION);

        // JwtService ne catch pas l'expiration : ExpiredJwtException remonte au filtre
        assertThatThrownBy(() -> jwtService.isTokenValid(tokenExpire, userDetails))
                .isInstanceOf(io.jsonwebtoken.ExpiredJwtException.class);
    }

    // ─── TOKEN AVEC CLAIMS SUPPLEMENTAIRES ───────────────────────────────────

    @Test
    @DisplayName("generateToken avec claims supplémentaires → token valide")
    void generateToken_avecClaims_retourneTokenValide() {
        java.util.Map<String, Object> claims = new java.util.HashMap<>();
        claims.put("role", "CLIENT");
        claims.put("userId", 1L);

        String token = jwtService.generateToken(claims, userDetails);

        assertThat(token).isNotNull();
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
        assertThat(jwtService.extractUsername(token)).isEqualTo("test@test.com");
    }

    // ─── TOKEN ALTERE ────────────────────────────────────────────────────────

    @Test
    @DisplayName("token altéré → lève exception à l'extraction")
    void extractUsername_tokenAltere_leveException() {
        String token = jwtService.generateToken(userDetails);
        String tokenAltere = token.substring(0, token.length() - 5) + "XXXXX";

        assertThatThrownBy(() -> jwtService.extractUsername(tokenAltere))
                .isInstanceOf(Exception.class);
    }
}
