# Documentation des DTO

Ce document decrit les DTO utilises par l'API Sporthub Backend. Les DTO separent les contrats HTTP des entites JPA internes.

## Conventions

- Les DTO suffixes par `Request` sont utilises dans les corps de requete.
- Les DTO suffixes par `Response` sont renvoyes par les endpoints.
- Les dates utilisent les types Java `LocalDate`, `LocalTime` et `LocalDateTime`.
- Les enums sont serialises en JSON sous forme de chaine, par exemple `"CLIENT"` ou `"CONFIRMEE"`.

## Enums utilises

### Role

Valeurs :

- `CLIENT`
- `COACH`
- `GESTIONNAIRE`

Point d'attention : `SecurityConfig` reference aussi le role `ADMIN` pour `/api/admin/**`, mais `ADMIN` n'existe pas actuellement dans l'enum `Role`.

### TypeTerrain

Valeurs :

- `FOOT`
- `TENNIS`
- `BASKET`

### StatutDisponibilite

Valeurs :

- `DISPONIBLE`
- `RESERVE`

### StatutReservation

Valeurs :

- `EN_ATTENTE`
- `CONFIRMEE`
- `REFUSEE`
- `ANNULEE`

### StatutSeance

Valeurs :

- `EN_ATTENTE`
- `CONFIRMEE`
- `REFUSEE`
- `ANNULEE`

### MethodePaiement

Valeurs :

- `WAVE`
- `ORANGE_MONEY`

### StatutPaiement

Valeurs :

- `EN_ATTENTE`
- `SUCCES`
- `ECHEC`

## Auth DTO

### RegisterRequest

Utilise pour l'inscription via `POST /api/auth/register`.

| Champ | Type | Validation | Description |
|---|---|---|---|
| `nom` | `String` | `@NotBlank` | Nom de l'utilisateur. |
| `prenom` | `String` | `@NotBlank` | Prenom de l'utilisateur. |
| `email` | `String` | `@Email` | Adresse email, utilisee comme identifiant. |
| `motDePasse` | `String` | `@NotBlank`, `@Size(min = 8)` | Mot de passe en clair dans la requete, encode ensuite avec BCrypt. |
| `telephone` | `String` | Aucune annotation | Numero de telephone. Le service verifie son unicite. |
| `role` | `Role` | Aucune annotation | Type de compte a creer. |
| `adresse` | `String` | Aucune annotation | Champ specifique client. |
| `ville` | `String` | Aucune annotation | Champ specifique client. |
| `description` | `String` | Aucune annotation | Champ specifique coach. |
| `experience` | `String` | Aucune annotation | Champ specifique coach. |
| `tarif` | `Double` | Aucune annotation | Tarif horaire du coach. |
| `adresseSalle` | `String` | Aucune annotation | Adresse de la salle du coach. |
| `imageUrl` | `String` | Aucune annotation | Image du coach. |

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

### LoginRequest

Utilise pour la connexion via `POST /api/auth/login`.

| Champ | Type | Validation | Description |
|---|---|---|---|
| `email` | `String` | `@Email` | Email de connexion. |
| `motDePasse` | `String` | `@NotBlank` | Mot de passe. |

Exemple :

```json
{
  "email": "aminata@example.com",
  "motDePasse": "password123"
}
```

### AuthResponse

Retourne apres inscription ou connexion.

| Champ | Type | Description |
|---|---|---|
| `token` | `String` | JWT a envoyer ensuite dans `Authorization: Bearer <token>`. |
| `userId` | `Long` | Identifiant de l'utilisateur. |
| `nom` | `String` | Nom. |
| `prenom` | `String` | Prenom. |
| `email` | `String` | Email. |
| `role` | `Role` | Role utilisateur. |

## User / Coach DTO

### CoachResponse

Retourne les informations publiques ou personnelles d'un coach.

| Champ | Type | Description |
|---|---|---|
| `id` | `Long` | Identifiant du coach. |
| `nom` | `String` | Nom. |
| `prenom` | `String` | Prenom. |
| `email` | `String` | Email. |
| `telephone` | `String` | Telephone. |
| `description` | `String` | Description du coach. |
| `experience` | `String` | Experience. |
| `tarif` | `Double` | Tarif horaire. |
| `adresseSalle` | `String` | Adresse de la salle. |
| `noteMoyenne` | `Double` | Moyenne des evaluations. |
| `imageUrl` | `String` | URL de l'image. |

### CoachUpdateRequest

Utilise pour modifier le profil du coach connecte via `PUT /api/coachs/me`.

| Champ | Type | Description |
|---|---|---|
| `description` | `String` | Nouvelle description. |
| `experience` | `String` | Nouvelle experience. |
| `tarif` | `Double` | Nouveau tarif horaire. |
| `adresseSalle` | `String` | Nouvelle adresse de salle. |
| `imageUrl` | `String` | Nouvelle image. |

## Terrain DTO

### TerrainRequest

Utilise pour creer ou modifier un terrain.

| Champ | Type | Validation | Description |
|---|---|---|---|
| `nom` | `String` | `@NotBlank` | Nom du terrain. |
| `localisation` | `String` | `@NotBlank` | Ville ou localisation. |
| `type` | `TypeTerrain` | `@NotNull` | Type du terrain. |
| `prixHeure` | `Double` | `@NotNull` | Prix par heure. |
| `description` | `String` | Aucune annotation | Description. |
| `imageUrl` | `String` | Aucune annotation | Image du terrain. |
| `gestionnaireId` | `Long` | Aucune annotation | Present dans le DTO, mais le service utilise surtout le gestionnaire connecte. |
| `noteMoyenne` | `double` | Aucune annotation | Note moyenne initiale ou modifiee. |

Exemple :

```json
{
  "nom": "Terrain Almadies",
  "localisation": "Dakar",
  "type": "FOOT",
  "prixHeure": 15000,
  "description": "Terrain synthetique",
  "imageUrl": "https://example.com/terrain.jpg"
}
```

### TerrainResponse

Retourne les informations d'un terrain.

| Champ | Type | Description |
|---|---|---|
| `id` | `Long` | Identifiant du terrain. |
| `nom` | `String` | Nom. |
| `localisation` | `String` | Localisation. |
| `type` | `TypeTerrain` | Type. |
| `prixHeure` | `Double` | Prix par heure. |
| `description` | `String` | Description. |
| `imageUrl` | `String` | Image. |
| `gestionnaireId` | `Long` | Identifiant du gestionnaire proprietaire. |
| `noteMoyenne` | `double` | Note moyenne. |

## Disponibilite DTO

### DisponibiliteRequest

Utilise pour creer une disponibilite de terrain.

| Champ | Type | Validation | Description |
|---|---|---|---|
| `jourSemaine` | `String` | `@NotNull` | Jour de la semaine, compare avec `DayOfWeek.name()`. |
| `dateDebut` | `LocalDate` | `@NotNull` | Debut de la periode. |
| `dateFin` | `LocalDate` | `@NotNull` | Fin de la periode. |
| `heureDebut` | `LocalTime` | `@NotNull` | Heure de debut. |
| `heureFin` | `LocalTime` | `@NotNull` | Heure de fin. |
| `terrainId` | `Long` | `@NotNull` | Terrain concerne. |

Exemple :

```json
{
  "jourSemaine": "MONDAY",
  "dateDebut": "2026-06-01",
  "dateFin": "2026-06-30",
  "heureDebut": "08:00:00",
  "heureFin": "18:00:00",
  "terrainId": 1
}
```

### DisponibiliteCoachRequest

Utilise pour creer une disponibilite du coach connecte.

| Champ | Type | Validation | Description |
|---|---|---|---|
| `jourSemaine` | `String` | `@NotNull` | Jour de la semaine. |
| `dateDebut` | `LocalDate` | `@NotNull` | Debut de la periode. |
| `dateFin` | `LocalDate` | `@NotNull` | Fin de la periode. |
| `heureDebut` | `LocalTime` | `@NotNull` | Heure de debut. |
| `heureFin` | `LocalTime` | `@NotNull` | Heure de fin. |

### DisponibiliteResponse

Retourne une disponibilite de terrain ou de coach.

| Champ | Type | Description |
|---|---|---|
| `id` | `Long` | Identifiant. |
| `jourSemaine` | `String` | Jour de la semaine. |
| `dateDebut` | `LocalDate` | Debut de periode. |
| `dateFin` | `LocalDate` | Fin de periode. |
| `heureDebut` | `LocalTime` | Heure de debut. |
| `heureFin` | `LocalTime` | Heure de fin. |
| `statut` | `StatutDisponibilite` | Statut. |
| `terrainId` | `Long` | Terrain associe, null si disponibilite coach. |
| `nomTerrain` | `String` | Nom du terrain, null si disponibilite coach. |
| `coachId` | `Long` | Coach associe, null si disponibilite terrain. |
| `nomCoach` | `String` | Nom du coach, null si disponibilite terrain. |

## Reservation DTO

### ReservationRequest

Utilise pour reserver un terrain.

| Champ | Type | Description |
|---|---|---|
| `terrainId` | `Long` | Terrain a reserver. |
| `dateReservation` | `LocalDate` | Date souhaitee. |
| `heureDebut` | `LocalTime` | Heure de debut. |
| `heureFin` | `LocalTime` | Heure de fin. |

Exemple :

```json
{
  "terrainId": 1,
  "dateReservation": "2026-06-10",
  "heureDebut": "10:00:00",
  "heureFin": "12:00:00"
}
```

### ReservationResponse

Retourne une reservation terrain.

| Champ | Type | Description |
|---|---|---|
| `id` | `Long` | Identifiant. |
| `dateReservation` | `LocalDate` | Date reservee. |
| `heureDebut` | `LocalTime` | Heure de debut. |
| `heureFin` | `LocalTime` | Heure de fin. |
| `montantTotal` | `Double` | Montant calcule selon la duree et le prix horaire du terrain. |
| `statut` | `StatutReservation` | Statut de la reservation. |
| `clientId` | `Long` | Identifiant du client. |
| `nomClient` | `String` | Nom complet du client. |
| `terrainId` | `Long` | Identifiant du terrain. |
| `nomTerrain` | `String` | Nom du terrain. |
| `localisationTerrain` | `String` | Localisation du terrain. |
| `paiementEffectue` | `Boolean` | Indique si le paiement est valide. |

## SeanceCoach DTO

### SeanceCoachRequest

Utilise pour demander une seance avec un coach.

| Champ | Type | Description |
|---|---|---|
| `coachId` | `Long` | Coach demande. |
| `dateSeance` | `LocalDate` | Date souhaitee. |
| `heureDebut` | `LocalTime` | Heure de debut. |
| `heureFin` | `LocalTime` | Heure de fin. |

Exemple :

```json
{
  "coachId": 2,
  "dateSeance": "2026-06-12",
  "heureDebut": "09:00:00",
  "heureFin": "10:00:00"
}
```

### SeanceCoachResponse

Retourne une seance coach.

| Champ | Type | Description |
|---|---|---|
| `id` | `Long` | Identifiant. |
| `dateSeance` | `LocalDate` | Date de seance. |
| `heureDebut` | `LocalTime` | Heure de debut. |
| `heureFin` | `LocalTime` | Heure de fin. |
| `montant` | `Double` | Montant calcule selon la duree et le tarif du coach. |
| `statut` | `StatutSeance` | Statut de la seance. |
| `clientId` | `Long` | Identifiant du client. |
| `nomClient` | `String` | Nom complet du client. |
| `coachId` | `Long` | Identifiant du coach. |
| `nomCoach` | `String` | Nom complet du coach. |
| `paiementEffectue` | `Boolean` | Indique si le paiement est valide. |

## Paiement DTO

### PaiementRequest

Utilise pour payer une reservation terrain ou une seance coach.

| Champ | Type | Description |
|---|---|---|
| `reservationId` | `Long` | Reservation terrain a payer. Null si paiement de seance coach. |
| `seanceCoachId` | `Long` | Seance coach a payer. Null si paiement de reservation terrain. |
| `methode` | `MethodePaiement` | Methode de paiement. |

Regle metier : un seul des champs `reservationId` ou `seanceCoachId` doit etre renseigne.

Exemple reservation :

```json
{
  "reservationId": 1,
  "seanceCoachId": null,
  "methode": "WAVE"
}
```

### PaiementResponse

Retourne les informations de paiement.

| Champ | Type | Description |
|---|---|---|
| `id` | `Long` | Identifiant du paiement. |
| `montant` | `Double` | Montant a payer. |
| `transactionId` | `String` | Identifiant interne de transaction. |
| `paymentUrl` | `String` | URL PayDunya de paiement. |
| `statut` | `StatutPaiement` | Statut du paiement. |

### PayDunyaInvoiceRequest

DTO interne utilise pour construire la requete envoyee a PayDunya.

| Champ | Type | Description |
|---|---|---|
| `invoice` | `Invoice` | Informations de facture. |
| `store` | `Store` | Informations de boutique. |
| `actions` | `Actions` | URLs de callback, retour et annulation. |

#### Invoice

| Champ | Type | Description |
|---|---|---|
| `total_amount` | `Double` | Montant total. |
| `description` | `String` | Description de la transaction. |

#### Store

| Champ | Type | Description |
|---|---|---|
| `name` | `String` | Nom de la boutique. |

#### Actions

| Champ | Type | Description |
|---|---|---|
| `callback_url` | `String` | URL de callback PayDunya. |
| `return_url` | `String` | URL de retour en cas de succes. |
| `cancel_url` | `String` | URL de retour en cas d'annulation. |

### PayDunyaResponse

DTO representant une reponse PayDunya.

| Champ | Type | Description |
|---|---|---|
| `response_code` | `String` | Code reponse PayDunya. |
| `response_text` | `String` | Message PayDunya. |
| `token` | `Token` | Objet contenant le token de facture. |

#### Token

| Champ | Type | Description |
|---|---|---|
| `token` | `String` | Token de facture PayDunya. |

## Evaluation DTO

### EvaluationRequest

Utilise pour evaluer un terrain ou un coach.

| Champ | Type | Description |
|---|---|---|
| `note` | `Integer` | Note donnee. |
| `commentaire` | `String` | Commentaire. |
| `reservationId` | `Long` | Reservation terrain a evaluer. Null si evaluation coach. |
| `seanceCoachId` | `Long` | Seance coach a evaluer. Null si evaluation terrain. |

Regle metier : renseigner `reservationId` pour noter un terrain, ou `seanceCoachId` pour noter un coach.

Exemple :

```json
{
  "note": 5,
  "commentaire": "Tres bonne experience",
  "reservationId": 1,
  "seanceCoachId": null
}
```

### EvaluationResponse

Retourne une evaluation.

| Champ | Type | Description |
|---|---|---|
| `id` | `Long` | Identifiant. |
| `note` | `Integer` | Note. |
| `commentaire` | `String` | Commentaire. |
| `nomClient` | `String` | Nom du client qui a evalue. |
| `terrainId` | `Long` | Terrain evalue, null si evaluation coach. |
| `nomTerrain` | `String` | Nom du terrain, null si evaluation coach. |
| `coachId` | `Long` | Coach evalue, null si evaluation terrain. |
| `nomCoach` | `String` | Nom du coach, null si evaluation terrain. |

## Shared DTO

### PageResponse<T>

Wrapper de pagination utilise par plusieurs endpoints.

| Champ | Type | Description |
|---|---|---|
| `content` | `List<T>` | Elements de la page. |
| `page` | `int` | Numero de page courant. |
| `size` | `int` | Taille demandee. |
| `totalElements` | `long` | Nombre total d'elements. |
| `totalPages` | `int` | Nombre total de pages. |
| `currentPage` | `int` | Numero de page courant, doublon de `page`. |
| `pageSize` | `int` | Taille de page, doublon de `size`. |
| `first` | `boolean` | Indique si c'est la premiere page. |
| `last` | `boolean` | Indique si c'est la derniere page. |

### RestResponse<T>

Wrapper utilise par le gestionnaire global d'exceptions.

| Champ | Type | Description |
|---|---|---|
| `success` | `boolean` | Resultat de l'operation. |
| `status` | `HttpStatus` | Statut HTTP. |
| `message` | `String` | Message lisible. |
| `data` | `T` | Donnees retournees, null en cas d'erreur. |
| `timestamp` | `LocalDateTime` | Date et heure de la reponse. |
