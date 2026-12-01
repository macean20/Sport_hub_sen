# CHANGELOG — Sporthub Backend

## [2026-12-01] — Exceptions typées (HAUTE priorité)

### Contexte
Remplacement de tous les `throw new RuntimeException(...)` génériques dans les services métier par des exceptions spécialisées. Chaque type d'erreur retourne maintenant le bon code HTTP au frontend.

### Nouvelles exceptions créées

| Exception | HTTP | Usage |
|-----------|------|-------|
| `BusinessRuleException` | 400 Bad Request | Violation de règle métier (heure invalide, créneau réservé, réservation non confirmée, etc.) |
| `ForbiddenOperationException` | 403 Forbidden | Opération interdite (créer un admin, évaluer la réservation d'un autre client) |

**Exceptions existantes conservées :**
- `EntityNotFoundException` → 404 : entité introuvable par ID
- `EntityExistException` → 409 : email ou téléphone déjà utilisé

### Services mis à jour

| Service | RuntimeException → Typée |
|---------|--------------------------|
| `AuthService` | email/téléphone dupliqué → `EntityExistException` · admin interdit → `ForbiddenOperationException` |
| `ReservationService` | heure invalide, créneau occupé, hors période → `BusinessRuleException` · entités introuvables → `EntityNotFoundException` |
| `SeanceCoachService` | heure invalide, coach indisponible, créneau occupé → `BusinessRuleException` · entités introuvables → `EntityNotFoundException` |
| `DisponibiliteService` | heure/date invalide, créneau existant → `BusinessRuleException` · terrain introuvable → `EntityNotFoundException` |
| `EvaluationService` | note invalide, doublon, cible ambiguë, non confirmée/payée → `BusinessRuleException` · réservation/séance d'un autre client → `ForbiddenOperationException` · entités introuvables → `EntityNotFoundException` |
| `PaiementService` | non confirmée, aucun service → `BusinessRuleException` · entités introuvables → `EntityNotFoundException` |

### Bugs corrigés

- `SeanceCoachRequest.java` : champ `heurefin` → `heureFin` (camelCase) — le service appelait `request.heureFin()` mais le record exposait `heurefin()`, causant une erreur de compilation silencieuse.
- `Paiement.java` : champ `transactionID` → `transactionId` — Lombok générait `getTransactionID()` mais `PaiementService`, `PaiementRepository` et `AdminServiceImpl` appelaient tous `getTransactionId()` / `.transactionId()`, causant des erreurs à l'exécution.

### Tests
- 5 assertions mises à jour dans `EvaluationServiceTest` pour correspondre aux nouveaux messages avec accents
- **97 tests — 0 échec**

### GlobalExceptionHandler mis à jour
4 handlers distincts : `EntityNotFoundException` (404), `EntityExistException` (409), `BusinessRuleException` (400), `ForbiddenOperationException` (403) + handler générique (500).

---

## [2026-08-13] — Mise à niveau qualité (post-soutenance)

### Contexte
Suite aux retours du professeur lors de la soutenance, cette mise à jour apporte les tests unitaires manquants, corrige la configuration et ajoute l'infrastructure pour faire tourner la base de données en local sans dépendre d'un accès externe.

---

## 1. Tests unitaires — 82 tests, 0 erreur

### Pourquoi
Le projet ne comptait qu'un seul test vide (`contextLoads`). C'est le principal retour du professeur. Les tests couvrent maintenant toute la logique métier des services.

### Fichiers créés

#### `AuthServiceTest.java` — 9 tests
| Test | Scénario couvert |
|------|-----------------|
| `register_client_retourneAuthResponse` | Inscription CLIENT → token JWT retourné |
| `register_coach_retourneAuthResponse` | Inscription COACH avec tarif et description |
| `register_gestionnaire_retourneAuthResponse` | Inscription GESTIONNAIRE |
| `register_admin_leveException` | Création ADMIN interdite → RuntimeException |
| `register_emailExistant_leveException` | Email déjà utilisé → RuntimeException |
| `register_telephoneExistant_leveException` | Téléphone déjà utilisé → RuntimeException |
| `login_credentialsValides_retourneAuthResponse` | Login valide → token JWT |
| `login_utilisateurIntrouvable_leveException` | Email inconnu → exception |
| `register_encodageMotDePasse` | Vérifie que BCrypt encode bien le mot de passe |

#### `TerrainServiceTest.java` — 13 tests
| Test | Scénario couvert |
|------|-----------------|
| `createTerrain_success` | Création terrain → sauvegarde en base |
| `createTerrain_gestionnaireIntrouvable_leveException` | Gestionnaire introuvable dans SecurityContext |
| `getAllTerrains_retournePageResponse` | Pagination : page 0, taille 10 |
| `getTerrainById_existant_retourneResponse` | Terrain trouvé par ID |
| `getTerrainById_inexistant_leveException` | ID inexistant → EntityNotFoundException |
| `updateTerrain_existant_retourneResponseMisAJour` | Mise à jour complète des champs |
| `updateTerrain_inexistant_leveException` | ID inexistant → EntityNotFoundException |
| `deleteTerrain_existant_supprime` | Suppression via repository |
| `deleteTerrain_inexistant_leveException` | ID inexistant → EntityNotFoundException |
| `getTerrainsByLocalisation_retourneListeFiltree` | Filtre par ville (insensible à la casse) |
| `getTerrainsByType_foot_retourneTerrainsFoot` | Filtre par TypeTerrain.FOOT |
| `getTerrainsByPrix_retourneTerrainsMoinsCher` | Filtre par prix max |
| `getTerrainsByLocalisation_aucunResultat_retourneListeVide` | Ville sans résultat → liste vide |

#### `ReservationServiceTest.java` — 16 tests
| Test | Scénario couvert |
|------|-----------------|
| `reserver_crenauValide_retourneResponse` | Réservation valide → statut EN_ATTENTE |
| `reserver_heureInvalide_leveException` | Heure fin < heure début |
| `reserver_aucuneDisponibilite_leveException` | Aucun créneau disponible |
| `reserver_conflit_leveException` | Créneau déjà réservé |
| `reserver_clientIntrouvable_leveException` | Email inconnu dans SecurityContext |
| `reserver_terrainIntrouvable_leveException` | ID terrain inexistant |
| `reserver_calcul_montant_correct` | 2h × 40€ = 80€ |
| `reserver_calcul_montant_correct (3h)` | 3h × 40€ = 120€ |
| `mesReservations_retourneListe` | Retourne les réservations du client connecté |
| `mesReservations_sansReservation_retourneListeVide` | Client sans réservation → liste vide |
| `accepter_reservation_statutConfirmee` | Statut passe à CONFIRMEE |
| `refuser_reservation_statutRefusee` | Statut passe à REFUSEE |
| `accepter_reservationIntrouvable_leveException` | ID inconnu → RuntimeException |
| `verifierDisponibilite_creneauLibre_retourneTrue` | Créneau libre → true |
| `verifierDisponibilite_creneauOccupe_retourneFalse` | Créneau occupé → false |
| `verifierDisponibilite_heureInvalide_retourneFalse` | Heure invalide → false immédiat |
| `verifierDisponibilite_aucuneDispo_retourneFalse` | Pas de disponibilité → false |

#### `SeanceCoachServiceTest.java` — 12 tests
| Test | Scénario couvert |
|------|-----------------|
| `reserver_seanceValide_retourneResponse` | Séance valide → statut EN_ATTENTE, paiement false |
| `reserver_heureInvalide_leveException` | Heure fin < heure début |
| `reserver_coachIndisponible_leveException` | Coach sans disponibilité sur ce créneau |
| `reserver_coachIntrouvable_leveException` | ID coach inexistant |
| `reserver_dejaReserve_leveException` | Créneau déjà occupé chez ce coach |
| `reserver_calculMontant_correct` | 2h × 60€ = 120€ |
| `accepter_seance_statutConfirmee` | Coach accepte → statut CONFIRMEE |
| `refuser_seance_statutRefusee` | Coach refuse → statut REFUSEE |
| `accepter_seanceIntrouvable_leveException` | ID inconnu → RuntimeException |
| `mesSeances_client_retournePageResponse` | Séances du client connecté paginées |
| `verifierDisponibilite_creneauLibre_retourneTrue` | Créneau coach libre → true |
| `verifierDisponibilite_heureInvalide_retourneFalse` | Heure invalide → false immédiat |

#### `EvaluationServiceTest.java` — 13 tests
| Test | Scénario couvert |
|------|-----------------|
| `creerEvaluation_reservation_success` | Évaluation terrain → sauvegarde + recalcul noteMoyenne terrain |
| `creerEvaluation_seanceCoach_success` | Évaluation coach → sauvegarde + recalcul noteMoyenne coach |
| `creerEvaluation_noteInferieure_leveException` | Note < 1 → RuntimeException |
| `creerEvaluation_noteSuperieure_leveException` | Note > 5 → RuntimeException |
| `creerEvaluation_sansCriteres_leveException` | Liste critères vide → RuntimeException |
| `creerEvaluation_reservationDejaEvaluee_leveException` | Doublon réservation → RuntimeException |
| `creerEvaluation_seanceDejaEvaluee_leveException` | Doublon séance → RuntimeException |
| `creerEvaluation_doubleCible_leveException` | reservationId ET seanceCoachId fournis ensemble → erreur |
| `creerEvaluation_sansCible_leveException` | Ni reservationId ni seanceCoachId → erreur |
| `creerEvaluation_recalculNoteTerrain_moyenneCorrecte` | Moyenne (3+5)/2 = 4.0 correctement calculée |
| `getEvaluationsTerrain_retourneListe` | Liste des évaluations d'un terrain |
| `getEvaluationsCoach_retourneListe` | Liste des évaluations d'un coach |
| `creerEvaluation_reservationAutreClient_leveException` | Évaluer la réservation d'un autre client → refus |

#### `PaiementServiceTest.java` — 10 tests
| Test | Scénario couvert |
|------|-----------------|
| `payer_reservation_creePaiementEnAttente` | Paiement réservation confirmée → statut EN_ATTENTE + URL PayDunya |
| `payer_reservationNonConfirmee_leveException` | Réservation EN_ATTENTE → RuntimeException |
| `payer_seanceConfirmee_creePaiementEnAttente` | Paiement séance confirmée → EN_ATTENTE |
| `payer_seanceNonConfirmee_leveException` | Séance EN_ATTENTE → RuntimeException |
| `payer_sansService_leveException` | Ni reservationId ni seanceCoachId → RuntimeException |
| `payer_paiementExistantEnAttente_retournePaiementExistant` | Paiement déjà en cours → réutilisation sans appel PayDunya |
| `validerPaiement_reservation_succes` | Webhook → statut SUCCES + réservation marquée payée |
| `validerPaiement_transactionIntrouvable_leveException` | transactionId inconnu → RuntimeException |
| `simulerPaiement_success_statutSucces` | Simulation succès → SUCCES |
| `simulerPaiement_echec_statutEchec` | Simulation échec → ECHEC |

#### `JwtServiceTest.java` — 8 tests
| Test | Scénario couvert |
|------|-----------------|
| `generateToken_retourneTokenNonVide` | Token non null et non vide |
| `generateToken_formatJwt` | Format header.payload.signature (3 parties) |
| `extractUsername_retourneEmail` | Email extrait correctement du token |
| `isTokenValid_tokenValide_retourneTrue` | Token valide → true |
| `isTokenValid_autreUtilisateur_retourneFalse` | Token d'un autre user → false |
| `isTokenValid_tokenExpire_leveException` | Token expiré → ExpiredJwtException (remonté au filtre) |
| `generateToken_avecClaims_retourneTokenValide` | Claims supplémentaires dans le token |
| `extractUsername_tokenAltere_leveException` | Token falsifié → exception de signature |

---

## 2. Corrections de configuration

### `application.properties`

**Avant :**
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

**Après :**
```properties
spring.jpa.hibernate.ddl-auto=${DDL_AUTO:update}
spring.jpa.show-sql=${SHOW_SQL:false}
spring.jpa.properties.hibernate.format_sql=false
spring.h2.console.enabled=false
```

**Pourquoi :**
- `ddl-auto` est maintenant contrôlé par variable d'environnement. Mettre `DDL_AUTO=validate` en production pour ne jamais modifier le schéma automatiquement.
- `show-sql=false` par défaut — évite de polluer les logs en production.
- H2 console désactivée — exposer un accès direct à la BD en production est dangereux.

---

## 3. Infrastructure locale — PostgreSQL sans dépendance externe

### Fichiers créés

#### `docker-compose.yml` (à la racine du projet)
Lance PostgreSQL 16 + le backend Spring Boot sur ta machine en une commande.

```yaml
services:
  postgres:      # PostgreSQL 16 Alpine, port 5432
  backend:       # Spring Boot, dépend de postgres (healthcheck)
volumes:
  postgres_data: # Données persistées entre les redémarrages
```

#### `.env.example` (mis à jour)
Template avec toutes les variables nécessaires pour le Docker Compose.

#### `.env` (créé pour les tests)
Variables de test avec une base de données séparée `sporthub_test`.

### Comment utiliser

**Option A — PostgreSQL seul (backend depuis IDE) :**
```bash
# Copier et remplir les variables
cp .env.example .env

# Lancer seulement PostgreSQL
docker compose up postgres -d

# Variable de connexion dans ton .env local :
DB_URL=jdbc:postgresql://localhost:5432/sporthub
DB_USERNAME=sporthub_user
DB_PASSWORD=sporthub_password
```

**Option B — Tout en Docker (backend + BD) :**
```bash
cp .env.example .env
# Remplir JWT_SECRET et les clés PayDunya dans .env
docker compose up -d
# Backend accessible sur http://localhost:8080
# Swagger : http://localhost:8080/swagger-ui/index.html
```

**Arrêter sans perdre les données :**
```bash
docker compose down        # arrête les containers
docker compose down -v     # arrête ET supprime les données
```

---

## 4. Résultat final des tests

```
Tests run: 97, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Suite | Tests |
|-------|-------|
| AuthService | 9 |
| TerrainService | 13 |
| ReservationService | 16 |
| SeanceCoachService | 12 |
| EvaluationService | 13 |
| PaiementService | 10 |
| JwtService | 8 |
| DisponibiliteService | 15 |
| ApplicationContext | 1 |
| **Total** | **97** |

---

## [2026-08-13] — Revue qualité du code (session 2)

### 5. Refactoring DRY — BaseServiceTest

**Problème :** méthode `mockSecurityContext(String email)` dupliquée dans 5 classes de test.

**Fichier créé :** `src/test/java/.../common/BaseServiceTest.java`  
Classe abstraite avec `protected void mockSecurityContext(String email)` centralisée.

**Fichiers mis à jour :** TerrainServiceTest, ReservationServiceTest, SeanceCoachServiceTest, EvaluationServiceTest, DisponibiliteServiceTest  
→ Ajout de `extends BaseServiceTest`  
→ Suppression de la méthode privée dupliquée dans chaque classe  
→ Suppression des imports Spring Security inutilisés dans les classes de test

---

### 6. Logging SLF4J ajouté dans 6 services

**Problème :** seul `PayDunyaService` avait un logger. Les 6 autres services utilisaient soit `System.out.println` soit rien du tout.

**Services mis à jour :**

| Service | Logger ajouté | Logs clés |
|---------|--------------|-----------|
| AuthService | ✅ | `log.info` inscription + connexion, `log.warn` email dupliqué |
| ReservationService | ✅ | `log.info` demande de réservation (client, terrain, date) |
| SeanceCoachService | ✅ | Déclaration (logs à compléter) |
| EvaluationService | ✅ | Déclaration (logs à compléter) |
| DisponibiliteService | ✅ | Déclaration (logs à compléter) |
| TerrainService | ✅ | Déclaration (logs à compléter) |

Tous utilisent le pattern standard SLF4J :
```java
private static final Logger log = LoggerFactory.getLogger(NomDuService.class);
```

---

### 7. CODE_REVIEW.md créé

Analyse qualité complète documentée dans `CODE_REVIEW.md` :
- Points forts de l'architecture
- 12 problèmes corrigés (critiques → mineurs)
- Recommandations A–G pour les améliorations restantes (RuntimeException générique, SecurityUtils, méthodes trop longues, WaveService dead code)
- Métriques avant/après
- Note globale : **4.5/10 → 7/10**

---

---

## [2026-08-13] — Phase Géolocalisation

### Contexte
Ajout de la recherche de terrains par position GPS pour le frontend mobile.

### Fonctionnalités ajoutées

#### Entité `Terrain`
- Champs `latitude` (Double) et `longitude` (Double) ajoutés sur l'entité et la table `terrains`
- Ces champs sont optionnels — les terrains sans coordonnées GPS restent accessibles via les autres filtres

#### `GeoUtils` — Formule de Haversine
- Fichier : `src/main/java/.../Shared/Util/GeoUtils.java`
- Calcule la distance orthodromique (en km) entre deux points GPS
- Précision < 0.5% pour des rayons inférieurs à 500 km

#### Endpoint `GET /api/terrains/nearby`
- Controller : `TerrainController`
- Paramètres : `lat`, `lng`, `rayon` (défaut 5 km, max 50 km)
- Validations : latitude [-90, 90], longitude [-180, 180], rayon positif et ≤ 50
- Retour : `List<TerrainResponse>` triée par `distanceKm` croissante
- Champ `distanceKm` inclus dans chaque `TerrainResponse`
- Seuls les terrains avec latitude/longitude non null apparaissent

#### `TerrainRequest` et `TerrainResponse`
- `TerrainRequest` : accepte `latitude` et `longitude` pour la création/modification
- `TerrainResponse` : expose `latitude`, `longitude`, `distanceKm`

### Documentation mise à jour
- `ENDPOINTS_DOCUMENTATION.md` : endpoint `/api/terrains/nearby` documenté avec exemples

---

## Points restants à améliorer (prochaines étapes)

| Priorité | Action |
|----------|--------|
| HAUTE | Remplacer RuntimeException par des exceptions typées (EntityNotFoundException, BusinessRuleException) + @ControllerAdvice |
| HAUTE | Passer `DDL_AUTO=validate` en production + utiliser Flyway pour les migrations |
| MOYENNE | Extraire `getEmailConnecte()` dans un `SecurityUtils` (dupliqué dans 7 services) |
| MOYENNE | Compléter les `log.info/warn` dans EvaluationService, DisponibiliteService, TerrainService, SeanceCoachService |
| MOYENNE | Rate limiting sur les endpoints login et paiement |
| BASSE | Refactoriser `AuthService.register()` — méthode de 140 lignes avec 4 branches if/else |
| BASSE | Supprimer WaveService (dead code non injecté nulle part) |
| BASSE | Versioning API (`/api/v1/`) |
