# Documentation des endpoints

Ce document liste les endpoints exposes par les controllers du backend Sporthub.

## Regles globales

Base locale par defaut :

```text
http://localhost:8080
```

Authentification :

```text
Authorization: Bearer <token>
```

Configuration actuelle de securite :

- `/api/auth/**` est public.
- `/api/admin/**` est reserve a `ADMIN`, mais `ADMIN` n'est pas dans l'enum `Role`.
- Tous les autres endpoints demandent un utilisateur authentifie, sauf modification explicite de `SecurityConfig`.
- Les annotations `@PreAuthorize` ajoutent des restrictions par role sur certains endpoints.

## Auth

Controller : `AuthController`

Base path :

```text
/api/auth
```

### POST /api/auth/register

Inscrit un nouvel utilisateur.

| Element | Valeur |
|---|---|
| Acces | Public |
| Body | `RegisterRequest` |
| Reponse | `AuthResponse` |
| Status succes | `201 Created` |

Exemple :

```json
{
  "nom": "Diop",
  "prenom": "Aminata",
  "email": "aminata@example.com",
  "motDePasse": "password123",
  "telephone": "771234567",
  "role": "CLIENT",
  "adresse": "Dakar",
  "ville": "Dakar"
}
```

### POST /api/auth/login

Connecte un utilisateur et retourne un JWT.

| Element | Valeur |
|---|---|
| Acces | Public |
| Body | `LoginRequest` |
| Reponse | `AuthResponse` |
| Status succes | `200 OK` |

## Coachs

Controller : `CoachController`

Base path :

```text
/api/coachs
```

### GET /api/coachs

Liste les coachs avec pagination.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Query params | `page`, `size` |
| Reponse | `PageResponse<CoachResponse>` |

Parametres :

| Nom | Type | Defaut | Description |
|---|---|---|---|
| `page` | `int` | `0` | Numero de page. |
| `size` | `int` | `10` | Taille de page. |

### GET /api/coachs/{id}

Recupere un coach par son identifiant.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `id` |
| Reponse | `CoachResponse` |

### GET /api/coachs/me

Recupere le profil du coach connecte.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Reponse | `CoachResponse` |

### PUT /api/coachs/me

Modifie le profil du coach connecte.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Body | `CoachUpdateRequest` |
| Reponse | `CoachResponse` |

## Terrains

Controller : `TerrainController`

Base path :

```text
/api/terrains
```

### POST /api/terrains

Cree un terrain.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Body | `TerrainRequest` |
| Reponse | `TerrainResponse` |

Point d'attention : le service associe le terrain au gestionnaire connecte. Cet endpoint devrait donc etre utilise avec un utilisateur `GESTIONNAIRE`, meme si le controller n'a pas de `@PreAuthorize`.

### GET /api/terrains

Liste les terrains avec pagination.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Query params | `page`, `size` |
| Reponse | `PageResponse<TerrainResponse>` |

### GET /api/terrains/{id}

Recupere un terrain par son identifiant.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `id` |
| Reponse | `TerrainResponse` |

### PUT /api/terrains/{id}

Modifie un terrain.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `id` |
| Body | `TerrainRequest` |
| Reponse | `TerrainResponse` |

### DELETE /api/terrains/{id}

Supprime un terrain.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `id` |
| Reponse | `204 No Content` |

### GET /api/terrains/localisation

Filtre les terrains par localisation.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Query param | `ville` |
| Reponse | `List<TerrainResponse>` |

Exemple :

```text
GET /api/terrains/localisation?ville=Dakar
```

### GET /api/terrains/type

Filtre les terrains par type.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Query param | `type` |
| Reponse | `List<TerrainResponse>` |

Exemple :

```text
GET /api/terrains/type?type=FOOT
```

### GET /api/terrains/prix

Filtre les terrains dont le prix horaire est inferieur ou egal au prix donne.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Query param | `prix` |
| Reponse | `List<TerrainResponse>` |

### GET /api/terrains/nearby

Retourne les terrains dans un rayon autour d'une position GPS, tries par distance croissante.
Seuls les terrains ayant des coordonnees GPS (latitude/longitude) sont inclus dans les resultats.
La reponse inclut un champ `distanceKm` pour chaque terrain.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Query params | `lat`, `lng`, `rayon` (optionnel, defaut 5.0 km, max 50 km) |
| Reponse | `List<TerrainResponse>` (triee par distanceKm croissante) |

Validations :

| Param | Contrainte |
|---|---|
| `lat` | Entre -90 et 90 |
| `lng` | Entre -180 et 180 |
| `rayon` | Positif, max 50 km |

Exemple :

```text
GET /api/terrains/nearby?lat=14.6928&lng=-17.4467&rayon=10
```

Exemple de reponse (un terrain) :

```json
{
  "id": 1,
  "nom": "Terrain Almadies",
  "localisation": "Almadies, Dakar",
  "latitude": 14.7200,
  "longitude": -17.4900,
  "distanceKm": 3.7,
  "type": "FOOT",
  "prixHeure": 5000.0,
  "noteMoyenne": 4.2
}
```

## Gestionnaire

Controller : `GestionTerrainController`

Base path :

```text
/api/gestionnaire
```

Tous les endpoints de ce controller demandent le role `GESTIONNAIRE`.

### POST /api/gestionnaire/terrains

Cree un terrain pour le gestionnaire connecte.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Body | `TerrainRequest` |
| Reponse | `TerrainResponse` |

### GET /api/gestionnaire/terrains

Liste les terrains du gestionnaire connecte.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Reponse | `List<TerrainResponse>` |

### GET /api/gestionnaire/terrains/{id}

Recupere un terrain par identifiant.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `id` |
| Reponse | `TerrainResponse` |

### PUT /api/gestionnaire/terrains/{id}

Modifie un terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `id` |
| Body | `TerrainRequest` |
| Reponse | `TerrainResponse` |

### DELETE /api/gestionnaire/terrains/{id}

Supprime un terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `id` |
| Reponse | `204 No Content` |

### POST /api/gestionnaire/disponibilites

Ajoute une disponibilite de terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Body | `DisponibiliteRequest` |
| Reponse | `DisponibiliteResponse` |

### GET /api/gestionnaire/terrains/{terrainId}/disponibilites

Liste toutes les disponibilites d'un terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `terrainId` |
| Reponse | `List<DisponibiliteResponse>` |

### GET /api/gestionnaire/terrains/{terrainId}/disponibles

Liste les disponibilites disponibles d'un terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `terrainId` |
| Reponse | `List<DisponibiliteResponse>` |

### PUT /api/gestionnaire/reservations/{reservationId}/accepter

Accepte une reservation terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `reservationId` |
| Reponse | `ReservationResponse` |

### PUT /api/gestionnaire/reservations/{reservationId}/refuser

Refuse une reservation terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `reservationId` |
| Reponse | `ReservationResponse` |

### GET /api/gestionnaire/reservations

Liste les reservations liees aux terrains du gestionnaire connecte.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Reponse | `List<ReservationResponse>` |

## Disponibilites

Controller : `DisponibiliteController`

Base path :

```text
/api/disponibilites
```

### POST /api/disponibilites

Ajoute une disponibilite pour un terrain.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` ou `ADMIN` selon `@PreAuthorize` |
| Body | `DisponibiliteRequest` |
| Reponse | `DisponibiliteResponse` |

Point d'attention : `ADMIN` est reference ici, mais absent de l'enum `Role`.

### GET /api/disponibilites/terrain/{terrainId}

Liste les disponibilites d'un terrain.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `terrainId` |
| Reponse | `List<DisponibiliteResponse>` |

### GET /api/disponibilites/terrain/{terrainId}/disponibles

Liste les disponibilites disponibles d'un terrain.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `terrainId` |
| Reponse | `List<DisponibiliteResponse>` |

### GET /api/disponibilites/coach/{coachId}

Liste les disponibilites d'un coach.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `coachId` |
| Reponse | `List<DisponibiliteResponse>` |

### POST /api/disponibilites/coach/me

Ajoute une disponibilite au coach connecte.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Body | `DisponibiliteCoachRequest` |
| Reponse | `DisponibiliteResponse` |

### GET /api/disponibilites/coach/me

Liste les disponibilites du coach connecte.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Reponse | `List<DisponibiliteResponse>` |

## Reservations

Controller : `ReservationController`

Base path :

```text
/api/reservations
```

### POST /api/reservations

Cree une reservation de terrain.

| Element | Valeur |
|---|---|
| Acces | `CLIENT` |
| Body | `ReservationRequest` |
| Reponse | `ReservationResponse` |

Regles principales :

- l'heure de fin doit etre apres l'heure de debut ;
- le terrain doit avoir une disponibilite couvrant le creneau ;
- le creneau ne doit pas chevaucher une autre reservation ;
- la reservation est creee avec le statut `EN_ATTENTE`.

### GET /api/reservations/me

Liste les reservations du client connecte.

| Element | Valeur |
|---|---|
| Acces | `CLIENT` |
| Reponse | `List<ReservationResponse>` |

### PUT /api/reservations/{id}/accepter

Accepte une reservation.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `id` |
| Reponse | `ReservationResponse` |

### PUT /api/reservations/{id}/refuser

Refuse une reservation.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Path variable | `id` |
| Reponse | `ReservationResponse` |

### GET /api/reservations/check

Verifie si un creneau terrain est disponible.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Query params | `terrainId`, `date`, `heureDebut`, `heureFin` |
| Reponse | `Boolean` |

Exemple :

```text
GET /api/reservations/check?terrainId=1&date=2026-06-10&heureDebut=10:00:00&heureFin=12:00:00
```

## Seances Coach

Controller : `SeanceCoachController`

Base path :

```text
/api/seances
```

### POST /api/seances

Cree une demande de seance avec un coach.

| Element | Valeur |
|---|---|
| Acces | `CLIENT` |
| Body | `SeanceCoachRequest` |
| Reponse | `SeanceCoachResponse` |

Regles principales :

- le coach doit exister ;
- le coach doit avoir une disponibilite couvrant le creneau ;
- le creneau ne doit pas deja etre reserve sauf si l'ancienne seance est `REFUSEE` ;
- la seance est creee avec le statut `EN_ATTENTE`.

### GET /api/seances/me

Liste les seances du client connecte avec pagination.

| Element | Valeur |
|---|---|
| Acces | `CLIENT` |
| Query params | `page`, `size` |
| Reponse | `PageResponse<SeanceCoachResponse>` |

### GET /api/seances/coach/me

Liste les seances du coach connecte avec pagination.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Query params | `page`, `size` |
| Reponse | `PageResponse<SeanceCoachResponse>` |

### PUT /api/seances/{id}/accepter

Accepte une seance coach.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Path variable | `id` |
| Reponse | `SeanceCoachResponse` |

### PUT /api/seances/{id}/refuser

Refuse une seance coach.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Path variable | `id` |
| Reponse | `SeanceCoachResponse` |

## Paiements

Controller : `PaiementController`

Base path :

```text
/api/paiements
```

### POST /api/paiements

Cree un paiement PayDunya pour une reservation terrain ou une seance coach.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Body | `PaiementRequest` |
| Reponse | `PaiementResponse` |

Regles principales :

- une reservation doit etre `CONFIRMEE` avant paiement ;
- une seance coach doit etre `CONFIRMEE` avant paiement ;
- le paiement est cree avec le statut `EN_ATTENTE` ;
- la reponse contient une `paymentUrl` PayDunya.

### PUT /api/paiements/success/{transactionId}

Valide manuellement un paiement.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `transactionId` |
| Reponse | `String` |

Effets :

- le paiement passe a `SUCCES` ;
- `paiementEffectue` passe a `true` sur la reservation ou la seance associee.

Point d'attention : ce endpoint sert de validation manuelle/mock. Le service PayDunya reference aussi un webhook `/api/paiements/webhook`, mais ce endpoint n'existe pas encore dans le controller.

### GET /api/paiements/gestionnaire/me

Liste les paiements lies aux terrains du gestionnaire connecte.

| Element | Valeur |
|---|---|
| Acces | `GESTIONNAIRE` |
| Reponse | `List<PaiementResponse>` |

### GET /api/paiements/coach/me

Liste les paiements lies aux seances du coach connecte.

| Element | Valeur |
|---|---|
| Acces | `COACH` |
| Reponse | `List<PaiementResponse>` |

## Evaluations

Controller : `EvaluationController`

Base path :

```text
/api/evaluations
```

### POST /api/evaluations

Cree une evaluation pour un terrain ou un coach.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Body | `EvaluationRequest` |
| Reponse | `EvaluationResponse` |

Regles principales :

- `reservationId` permet d'evaluer un terrain ;
- `seanceCoachId` permet d'evaluer un coach ;
- une meme reservation ou seance ne peut pas etre evaluee deux fois ;
- la note moyenne du terrain ou du coach est recalculee apres creation.

### GET /api/evaluations/terrain/{terrainId}

Liste les evaluations d'un terrain.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `terrainId` |
| Reponse | `List<EvaluationResponse>` |

### GET /api/evaluations/coach/{coachId}

Liste les evaluations d'un coach.

| Element | Valeur |
|---|---|
| Acces | Authentifie |
| Path variable | `coachId` |
| Reponse | `List<EvaluationResponse>` |

## Synthese rapide des routes

| Methode | Route | Acces | Body | Reponse |
|---|---|---|---|---|
| POST | `/api/auth/register` | Public | `RegisterRequest` | `AuthResponse` |
| POST | `/api/auth/login` | Public | `LoginRequest` | `AuthResponse` |
| GET | `/api/coachs` | Authentifie | Aucun | `PageResponse<CoachResponse>` |
| GET | `/api/coachs/{id}` | Authentifie | Aucun | `CoachResponse` |
| GET | `/api/coachs/me` | `COACH` | Aucun | `CoachResponse` |
| PUT | `/api/coachs/me` | `COACH` | `CoachUpdateRequest` | `CoachResponse` |
| POST | `/api/terrains` | Authentifie | `TerrainRequest` | `TerrainResponse` |
| GET | `/api/terrains` | Authentifie | Aucun | `PageResponse<TerrainResponse>` |
| GET | `/api/terrains/{id}` | Authentifie | Aucun | `TerrainResponse` |
| PUT | `/api/terrains/{id}` | Authentifie | `TerrainRequest` | `TerrainResponse` |
| DELETE | `/api/terrains/{id}` | Authentifie | Aucun | `Void` |
| GET | `/api/terrains/localisation` | Authentifie | Aucun | `List<TerrainResponse>` |
| GET | `/api/terrains/type` | Authentifie | Aucun | `List<TerrainResponse>` |
| GET | `/api/terrains/prix` | Authentifie | Aucun | `List<TerrainResponse>` |
| GET | `/api/terrains/nearby` | Authentifie | Aucun | `List<TerrainResponse>` (triée par distance) |
| POST | `/api/gestionnaire/terrains` | `GESTIONNAIRE` | `TerrainRequest` | `TerrainResponse` |
| GET | `/api/gestionnaire/terrains` | `GESTIONNAIRE` | Aucun | `List<TerrainResponse>` |
| GET | `/api/gestionnaire/terrains/{id}` | `GESTIONNAIRE` | Aucun | `TerrainResponse` |
| PUT | `/api/gestionnaire/terrains/{id}` | `GESTIONNAIRE` | `TerrainRequest` | `TerrainResponse` |
| DELETE | `/api/gestionnaire/terrains/{id}` | `GESTIONNAIRE` | Aucun | `Void` |
| POST | `/api/gestionnaire/disponibilites` | `GESTIONNAIRE` | `DisponibiliteRequest` | `DisponibiliteResponse` |
| GET | `/api/gestionnaire/terrains/{terrainId}/disponibilites` | `GESTIONNAIRE` | Aucun | `List<DisponibiliteResponse>` |
| GET | `/api/gestionnaire/terrains/{terrainId}/disponibles` | `GESTIONNAIRE` | Aucun | `List<DisponibiliteResponse>` |
| PUT | `/api/gestionnaire/reservations/{reservationId}/accepter` | `GESTIONNAIRE` | Aucun | `ReservationResponse` |
| PUT | `/api/gestionnaire/reservations/{reservationId}/refuser` | `GESTIONNAIRE` | Aucun | `ReservationResponse` |
| GET | `/api/gestionnaire/reservations` | `GESTIONNAIRE` | Aucun | `List<ReservationResponse>` |
| POST | `/api/disponibilites` | `GESTIONNAIRE` ou `ADMIN` | `DisponibiliteRequest` | `DisponibiliteResponse` |
| GET | `/api/disponibilites/terrain/{terrainId}` | Authentifie | Aucun | `List<DisponibiliteResponse>` |
| GET | `/api/disponibilites/terrain/{terrainId}/disponibles` | Authentifie | Aucun | `List<DisponibiliteResponse>` |
| GET | `/api/disponibilites/coach/{coachId}` | Authentifie | Aucun | `List<DisponibiliteResponse>` |
| POST | `/api/disponibilites/coach/me` | `COACH` | `DisponibiliteCoachRequest` | `DisponibiliteResponse` |
| GET | `/api/disponibilites/coach/me` | `COACH` | Aucun | `List<DisponibiliteResponse>` |
| POST | `/api/reservations` | `CLIENT` | `ReservationRequest` | `ReservationResponse` |
| GET | `/api/reservations/me` | `CLIENT` | Aucun | `List<ReservationResponse>` |
| PUT | `/api/reservations/{id}/accepter` | `GESTIONNAIRE` | Aucun | `ReservationResponse` |
| PUT | `/api/reservations/{id}/refuser` | `GESTIONNAIRE` | Aucun | `ReservationResponse` |
| GET | `/api/reservations/check` | Authentifie | Aucun | `Boolean` |
| POST | `/api/seances` | `CLIENT` | `SeanceCoachRequest` | `SeanceCoachResponse` |
| GET | `/api/seances/me` | `CLIENT` | Aucun | `PageResponse<SeanceCoachResponse>` |
| GET | `/api/seances/coach/me` | `COACH` | Aucun | `PageResponse<SeanceCoachResponse>` |
| PUT | `/api/seances/{id}/accepter` | `COACH` | Aucun | `SeanceCoachResponse` |
| PUT | `/api/seances/{id}/refuser` | `COACH` | Aucun | `SeanceCoachResponse` |
| POST | `/api/paiements` | Authentifie | `PaiementRequest` | `PaiementResponse` |
| PUT | `/api/paiements/success/{transactionId}` | Authentifie | Aucun | `String` |
| GET | `/api/paiements/gestionnaire/me` | `GESTIONNAIRE` | Aucun | `List<PaiementResponse>` |
| GET | `/api/paiements/coach/me` | `COACH` | Aucun | `List<PaiementResponse>` |
| POST | `/api/evaluations` | Authentifie | `EvaluationRequest` | `EvaluationResponse` |
| GET | `/api/evaluations/terrain/{terrainId}` | Authentifie | Aucun | `List<EvaluationResponse>` |
| GET | `/api/evaluations/coach/{coachId}` | Authentifie | Aucun | `List<EvaluationResponse>` |
