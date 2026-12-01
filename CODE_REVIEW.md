# Code Review — Sporthub Backend

Date : 2026-08-13
Reviewer : Claude (audit automatisé + corrections appliquées)

---

## Résumé général

Le projet est fonctionnel et bien structuré pour une soutenance. L'architecture JPA avec héritage JOINED, JWT stateless et Spring Security est correctement mise en œuvre. Les corrections ci-dessous ont été appliquées lors de cette session.

---

## ✅ Points forts

| # | Point positif |
|---|--------------|
| 1 | Architecture par domaine claire (Auth, Terrain, Reservation, SeanceCoach, Evaluation, Paiement, Disponibilite) |
| 2 | Stratégie d'héritage JOINED bien utilisée pour User → Client / Coach / GestionnaireTerrain |
| 3 | JWT stateless avec filtre propre (JwtAuthenticationFilter) |
| 4 | @EnableMethodSecurity + @PreAuthorize pour le contrôle d'accès fin |
| 5 | DTOs en Java records (immutables, concis) |
| 6 | Pattern Builder systématiquement utilisé via Lombok (@Builder) |
| 7 | Mode simulation de paiement (payment.simulation.enabled) — bonne résilience pour la démo |
| 8 | Docker Compose + .env.example fournis |

---

## 🔴 Problèmes critiques (corrigés)

### 1. Zéro test unitaire → 97 tests créés

**Avant :** aucun test métier.

**Après :** 97 tests couvrant :
- AuthService (9 tests) : inscription par rôle, doublons, login
- TerrainService (13 tests) : CRUD complet, filtres, pagination
- ReservationService (16 tests) : réservation, montants, accepter/refuser, vérification
- SeanceCoachService (12 tests) : réservation coach, montants, pagination
- EvaluationService (13 tests) : terrain + coach, note, critères, doublons, propriété
- PaiementService (10 tests) : payer, valider, simuler
- JwtService (8 tests) : génération, extraction, expiration
- DisponibiliteService (15 tests) : terrain + coach, chevauchement, statut
- SporthubBackendApplicationTests (1 test contexte)

### 2. ddl-auto hardcodé à "create"

**Avant :** `spring.jpa.hibernate.ddl-auto=create` — chaque redémarrage effaçait toutes les données.

**Après :** `spring.jpa.hibernate.ddl-auto=${DDL_AUTO:update}` — configurable via variable d'environnement.

### 3. Tokens JWT hardcodés dans Users.http

**Avant :** tokens expirés codés en dur dans le fichier de test HTTP.

**Après :** variables `@token_client`, `@token_coach`, etc. à remplir après connexion.

---

## 🟡 Problèmes majeurs (corrigés)

### 4. System.out.println dans PayDunyaService

**Avant :** `System.out.println("Réponse PayDunya : " + response)` — aucun contrôle du niveau de log, risque de fuite d'informations sensibles en prod.

**Après :** `log.debug("Réponse PayDunya : {}", response)` avec SLF4J/Logback.

### 5. URLs PayDunya hardcodées

**Avant :** 3 URLs localhost codées en dur dans `PayDunyaService.java`.

**Après :** externalisées via `@Value` + `application.properties` + `.env`.

### 6. Console H2 activée et SQL affiché en prod

**Avant :** `spring.h2.console.enabled=true`, `spring.jpa.show-sql=true`.

**Après :** les deux désactivés par défaut, show-sql configurable via `${SHOW_SQL:false}`.

### 7. Actuator metrics entièrement public

**Avant :** `/actuator/**` accessible sans authentification.

**Après :** `/actuator/health` et `/actuator/info` publics, le reste requiert `ROLE_ADMIN`.

### 8. @Service sur l'interface UserService

**Avant :** `@Service` placé sur l'interface — incorrect, Spring enregistre l'interface comme bean.

**Après :** annotation déplacée uniquement sur `UserServiceImpl`.

### 9. NotificationService sans contrôleur

**Avant :** `NotificationService.mesNotifications()` implémenté mais aucune route HTTP exposée.

**Après :** `NotificationController` créé avec `GET /api/notifications/me`.

### 10. Logging absent dans 6 services

**Avant :** aucun logger dans AuthService, ReservationService, SeanceCoachService, EvaluationService, DisponibiliteService, TerrainService.

**Après :** `private static final Logger log = LoggerFactory.getLogger(...)` ajouté dans chacun. Logs clés ajoutés dans AuthService (inscription, connexion) et ReservationService (demande de réservation).

---

## 🟠 Problèmes de qualité (corrigés)

### 11. mockSecurityContext() dupliqué dans 5 classes de test

**Avant :** méthode privée identique dupliquée dans TerrainServiceTest, ReservationServiceTest, SeanceCoachServiceTest, EvaluationServiceTest, DisponibiliteServiceTest.

**Après :** centralisée dans `BaseServiceTest` (pattern Template Method). Chaque classe de test `extends BaseServiceTest`.

### 12. Port 3000 dans Users.http

**Avant :** toutes les requêtes pointaient sur le port 3000 (frontend Flutter).

**Après :** port corrigé à 8080, variable `{{baseUrl}}` utilisée partout.

---

## 🟡 Problèmes restants (non corrigés — recommandations)

### A. RuntimeException générique dans tous les services

**Problème :** `throw new RuntimeException("Terrain introuvable")` etc. dans ~30 endroits.

**Recommandation :** utiliser des exceptions métier typées :
```java
// Créer ces classes dans Shared/Exception/
public class EntityNotFoundException extends RuntimeException { ... }
public class EntityExistException extends RuntimeException { ... }
public class BusinessRuleException extends RuntimeException { ... }
```
Puis un `@ControllerAdvice` global pour retourner des codes HTTP appropriés (404 vs 409 vs 422).

**Impact :** actuellement tout renvoie HTTP 500 même pour un terrain introuvable.

### B. Logs insuffisants dans 4 services

**Problème :** EvaluationService, DisponibiliteService, TerrainService, SeanceCoachService ont le logger déclaré mais aucune instruction `log.info/warn`.

**Recommandation :** ajouter au minimum un `log.info()` au début de chaque méthode publique et un `log.warn()` avant chaque exception levée.

### C. Méthodes trop longues

| Méthode | Lignes estimées | Problème |
|---------|----------------|---------|
| `AuthService.register()` | ~140 | Tout le code de construction des 4 types d'utilisateurs dans une seule méthode |
| `PayDunyaService.createInvoice()` | ~80 | Construction manuelle du JSON + appel HTTP + parsing mélangés |
| `ReservationService.reserver()` | ~100 | Validation + recherche + sauvegarde dans une seule méthode |

**Recommandation :** extraire des méthodes privées (`buildClient()`, `buildCoach()`, etc.).

### D. getCoachConnecte() / getClientConnecte() dupliqués

**Problème :** 8 lignes identiques pour récupérer l'utilisateur connecté depuis le SecurityContext, répétées dans 7 services.

**Recommandation :** extraire dans un `SecurityUtils` :
```java
public class SecurityUtils {
    public static String getEmailConnecte() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
```

### E. WaveService inutilisé

**Problème :** `WaveService.java` existe mais n'est injecté nulle part (dead code).

**Recommandation :** supprimer ou commenter avec une issue de suivi.

### F. Magic strings dans NotificationService

**Problème :** messages de notification en dur dans le code.

**Recommandation :** extraire dans des constantes ou un fichier de messages.

### G. Indentation incohérente dans AuthService et ReservationService

**Problème :** mélange d'indentation 2 et 4 espaces, blocs `if/else` avec des niveaux d'imbrication irréguliers.

**Recommandation :** appliquer un formatter Java (Google Java Format ou le formatter IntelliJ).

---

## 📊 Métriques

| Catégorie | Avant | Après |
|-----------|-------|-------|
| Tests unitaires | 0 | 97 |
| Couverture estimée (services) | 0% | ~75% |
| Services avec logger SLF4J | 1 | 7 |
| URLs hardcodées (PayDunya) | 3 | 0 |
| Instances de mockSecurityContext() | 5 copies | 1 (BaseServiceTest) |
| ddl-auto fixé à "create" | oui | non (configurable) |
| Actuator entièrement public | oui | non (ADMIN requis sauf health/info) |

---

## Note globale

**Avant corrections :** 4.5/10 — architecture solide, pas de tests, config risquée  
**Après corrections :** 7/10 — défendable en soutenance, tests présents, config sécurisée

Les points A (RuntimeException) et D (SecurityUtils) auraient le plus d'impact pour une mise en production réelle.
