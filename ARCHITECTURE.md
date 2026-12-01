# Architecture du projet Sporthub Backend

## Vue d'ensemble

Sporthub Backend est une API REST construite avec Spring Boot. Le projet gere une plateforme sportive avec trois profils principaux :

- Client : consulte les terrains/coachs, reserve un terrain ou une seance coach, paie et evalue.
- Coach : publie ses disponibilites, consulte ses seances, accepte ou refuse les demandes.
- Gestionnaire de terrain : gere ses terrains, leurs disponibilites, les reservations et les paiements lies a ses terrains.

L'application suit une architecture en couches, organisee par domaine metier. Chaque domaine contient generalement ses entites JPA, DTO, repositories, services et controllers.

## Stack technique

- Java 17
- Spring Boot 4.0.6
- Spring Web pour les endpoints REST
- Spring Data JPA pour la persistance
- Spring Security pour l'authentification et les autorisations
- JWT avec `jjwt` pour les tokens d'acces
- PostgreSQL comme base de donnees principale
- Spring WebFlux / WebClient pour l'integration PayDunya
- Lombok pour reduire le code boilerplate
- Maven pour le build
- Docker pour la conteneurisation

## Structure globale

```text
src/main/java/com/Sporthub/Sporthub_Backend
+-- Auth
|   +-- Controller
|   +-- Dto
|   +-- Security
|   +-- Service
+-- Config
+-- Disponibilite
|   +-- Controller
|   +-- Data
|   +-- Dto
|   +-- Repository
|   +-- Services
+-- Evaluation
|   +-- Controller
|   +-- Data
|   +-- DTO
|   +-- Repository
|   +-- Service
+-- Paiement
|   +-- Controller
|   +-- Data
|   +-- Dto
|   +-- Repository
|   +-- Service
+-- Reservation
|   +-- Controller
|   +-- Data
|   +-- DTO
|   +-- Repository
|   +-- Service
+-- SeanceCoach
|   +-- CONTROLLER
|   +-- Data
|   +-- Dto
|   +-- Repository
|   +-- Service
+-- Shared
|   +-- Exception
|   +-- Response
|   +-- mapper
+-- Terrain
|   +-- Controller
|   +-- Data
|   +-- DTO
|   +-- Repository
|   +-- Service
+-- User
    +-- Controller
    +-- Data
    +-- Dto
    +-- Repository
    +-- Service
```

## Architecture en couches

### Controllers

Les controllers exposent les endpoints REST. Ils recoivent les requetes HTTP, appliquent les annotations de securite si necessaire, puis deleguent la logique aux services.

Exemples :

- `AuthController` expose `/api/auth/register` et `/api/auth/login`.
- `TerrainController` expose les operations publiques ou generales sur les terrains.
- `GestionTerrainController` regroupe les actions reservees au gestionnaire connecte.
- `ReservationController` gere les reservations terrain.
- `SeanceCoachController` gere les demandes de seances avec coach.
- `PaiementController` gere la creation et la validation des paiements.
- `EvaluationController` gere les notes et commentaires.

### Services

Les services portent la logique metier. Ils recuperent l'utilisateur connecte, valident les donnees, verifient les conflits de creneaux, calculent les montants, modifient les statuts et construisent les DTO de reponse.

Exemples :

- `AuthService` cree les utilisateurs selon leur role et genere les JWT.
- `TerrainService` cree, modifie, supprime et filtre les terrains.
- `DisponibiliteService` gere les disponibilites des terrains et des coachs.
- `ReservationService` verifie les disponibilites, evite les chevauchements et cree les reservations.
- `SeanceCoachService` reserve une seance coach et gere l'acceptation/refus par le coach.
- `PaiementService` cree un paiement, appelle PayDunya et marque les services comme payes.
- `EvaluationService` cree une evaluation et recalcule la note moyenne du terrain ou du coach.

### Repositories

Les repositories etendent `JpaRepository` et utilisent les requetes derivees Spring Data JPA.

Ils gerent :

- la recherche par identifiant ;
- les filtres par localisation, type, prix ou gestionnaire ;
- la detection de conflits de disponibilite ;
- la recuperation des reservations par client ou gestionnaire ;
- la recuperation des paiements par coach ou gestionnaire ;
- la verification qu'une reservation ou seance n'a pas deja ete evaluee.

### Data / Entities

Les classes du dossier `Data` sont les entites JPA mappees vers la base de donnees. Elles representent le coeur du modele metier : utilisateurs, terrains, disponibilites, reservations, seances coach, paiements et evaluations.

### DTO

Les DTO servent a separer les donnees exposees par l'API des entites JPA internes.

- Les `Request` representent les payloads entrants.
- Les `Response` representent les donnees renvoyees au frontend.
- `PageResponse<T>` standardise les reponses paginees.

## Modele de donnees principal

### Utilisateurs

L'entite `User` est la classe mere des utilisateurs et implemente `UserDetails` pour Spring Security.

Elle contient :

- `id`
- `nom`
- `prenom`
- `email`
- `motDePasse`
- `telephone`
- `role`

L'heritage JPA utilise la strategie `JOINED`, ce qui cree une table commune `users` et des tables specialisees :

- `clients`
- `coachs`
- `gestionnaires`

Roles disponibles :

- `CLIENT`
- `COACH`
- `GESTIONNAIRE`
- `ADMIN`

### Terrain

Un `Terrain` appartient a un `GestionnaireTerrain`.

Il contient notamment :

- nom
- localisation
- type
- prix par heure
- description
- image
- note moyenne
- liste de disponibilites

### Disponibilite

Une `Disponibilite` represente un creneau recurrent sur une periode.

Elle peut etre liee soit :

- a un terrain ;
- a un coach.

Elle contient :

- jour de semaine
- heure de debut
- heure de fin
- date de debut
- date de fin
- statut

### Reservation

Une `Reservation` concerne un terrain.

Elle relie :

- un client ;
- un terrain ;
- une disponibilite ;
- un statut de reservation ;
- un indicateur de paiement.

Flux de statut typique :

```text
EN_ATTENTE -> CONFIRMEE -> paiement possible
EN_ATTENTE -> REFUSEE
```

### SeanceCoach

Une `SeanceCoach` concerne une reservation de coach.

Elle relie :

- un client ;
- un coach ;
- une disponibilite coach ;
- un statut de seance ;
- un indicateur de paiement.

Flux de statut typique :

```text
EN_ATTENTE -> CONFIRMEE -> paiement possible
EN_ATTENTE -> REFUSEE
```

### Paiement

Un `Paiement` peut concerner :

- une reservation terrain ;
- une seance coach.

Il contient :

- montant
- transaction id
- URL de paiement PayDunya
- date de paiement
- methode
- statut

### Evaluation

Une `Evaluation` peut viser :

- un terrain via une reservation ;
- un coach via une seance coach.

Apres creation, le service recalcule la note moyenne du terrain ou du coach.

## Securite

La securite est configuree dans `SecurityConfig`.

Principes :

- API stateless avec `SessionCreationPolicy.STATELESS`.
- CSRF desactive, adapte aux APIs REST stateless.
- `/api/auth/**` est public.
- `/api/admin/**` est reserve au role `ADMIN`.
- Tous les autres endpoints demandent une authentification.
- Les restrictions fines utilisent `@PreAuthorize`.

Exemples :

- `@PreAuthorize("hasRole('CLIENT')")` pour reserver.
- `@PreAuthorize("hasRole('COACH')")` pour accepter/refuser une seance coach.
- `@PreAuthorize("hasRole('GESTIONNAIRE')")` pour gerer les terrains.

Le filtre `JwtAuthenticationFilter` lit l'en-tete HTTP :

```text
Authorization: Bearer <token>
```

Puis il :

1. extrait l'email depuis le JWT ;
2. charge l'utilisateur via `ApplicationUserDetailsService` ;
3. valide le token avec `JwtService` ;
4. alimente le `SecurityContextHolder`.

## Flux metier principaux

### Inscription et connexion

```text
Client/Coach/Gestionnaire
-> POST /api/auth/register
-> AuthService
-> creation de l'entite specialisee
-> encodage BCrypt du mot de passe
-> generation JWT
-> retour AuthResponse
```

```text
Utilisateur
-> POST /api/auth/login
-> AuthenticationManager
-> verification email/mot de passe
-> generation JWT
-> retour AuthResponse
```

### Gestion des terrains

```text
Gestionnaire connecte
-> POST /api/gestionnaire/terrains
-> TerrainService
-> recuperation du gestionnaire via SecurityContextHolder
-> creation Terrain
-> sauvegarde JPA
```

Les terrains peuvent aussi etre consultes et filtres via `/api/terrains`.

### Reservation terrain

```text
Client connecte
-> POST /api/reservations
-> ReservationService
-> verification du client connecte
-> verification du terrain
-> verification de la disponibilite
-> verification du chevauchement
-> calcul du montant
-> creation reservation EN_ATTENTE
```

Le gestionnaire peut ensuite accepter ou refuser :

```text
PUT /api/gestionnaire/reservations/{id}/accepter
PUT /api/gestionnaire/reservations/{id}/refuser
```

### Reservation coach

```text
Client connecte
-> POST /api/seances
-> SeanceCoachService
-> verification du client
-> verification du coach
-> verification de la disponibilite coach
-> verification du chevauchement
-> calcul du montant
-> creation seance EN_ATTENTE
```

Le coach peut ensuite accepter ou refuser :

```text
PUT /api/seances/{id}/accepter
PUT /api/seances/{id}/refuser
```

### Paiement

```text
Client
-> POST /api/paiements
-> PaiementService
-> verification reservation/seance confirmee
-> creation transactionId interne
-> appel PayDunyaService
-> sauvegarde paiement EN_ATTENTE
-> retour paymentUrl
```

Validation actuelle :

```text
PUT /api/paiements/success/{transactionId}
-> PaiementService.validerPaiement
-> Paiement SUCCES
-> reservation.paiementEffectue = true
ou seanceCoach.paiementEffectue = true
```

### Evaluation

```text
Client connecte
-> POST /api/evaluations
-> EvaluationService
-> verification de la cible
-> verification qu'elle n'a pas deja ete evaluee
-> creation evaluation
-> recalcul note moyenne terrain ou coach
```

## Configuration

La configuration principale se trouve dans `src/main/resources/application.properties`.

Variables attendues :

```text
DB_URL
DB_USERNAME
DB_PASSWORD
SERVER_PORT
JWT_SECRET
JWT_EXPIRATION
PAYDUNYA_MASTER_KEY
PAYDUNYA_PRIVATE_KEY
PAYDUNYA_PUBLIC_KEY
PAYDUNYA_TOKEN
PAYDUNYA_BASE_URL
SPRING_PROFILES_ACTIVE
```

La base utilise PostgreSQL :

```properties
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Le profil actif par defaut est `dev`.

## Deploiement Docker

Le `Dockerfile` utilise un build multi-stage :

1. image Maven avec Java 17 pour compiler le projet ;
2. image JRE Java 17 pour executer le jar final.

Le jar execute est :

```text
Sporthub-Backend-0.0.1-SNAPSHOT.jar
```

Le conteneur expose le port `8080`.

## Reponses et erreurs transverses

### Pagination

`PageResponse<T>` encapsule les donnees paginees :

- contenu
- page
- taille
- nombre total d'elements
- nombre total de pages
- indicateurs `first` et `last`

### Gestion des exceptions

`GlobalExceptionHandler` centralise les erreurs :

- `EntityNotFoundException` -> HTTP 404
- `EntityExistException` -> HTTP 409
- exception generale -> HTTP 500

Les erreurs sont enveloppees dans `RestResponse`.

## Points d'attention techniques

- Plusieurs services utilisent encore `RuntimeException` directement ; il serait preferable de generaliser des exceptions metier plus precises.
- `UserService` et `UserServiceImpl` sont actuellement vides.
- Le package `SeanceCoach/CONTROLLER` est en majuscules alors que les autres packages utilisent `Controller`.
- Certaines routes de creation de terrain existent a la fois dans `/api/terrains` et `/api/gestionnaire/terrains`.
- Le webhook PayDunya est reference dans `PayDunyaService`, mais l'endpoint `/api/paiements/webhook` n'est pas encore implemente dans le controller.
- Les URLs de retour PayDunya sont codees en dur vers `localhost`; elles devraient etre externalisees dans la configuration pour la production.
- La validation des paiements se fait actuellement via un endpoint de succes manuel ; en production, il faudrait valider la transaction avec un webhook signe ou une verification cote fournisseur.
- Les controllers publics restent soumis a l'authentification globale sauf exceptions configurees dans `SecurityConfig`. Si certains endpoints doivent etre publics, ils doivent etre explicitement autorises.

## Resume

Le backend Sporthub est organise autour de domaines metier clairs. La logique principale suit le chemin :

```text
Controller -> Service -> Repository -> Entity -> Database
```

La securite JWT protege l'API, les roles controlent les operations sensibles, et les DTO isolent les contrats HTTP du modele JPA. Les deux grands parcours fonctionnels sont la reservation de terrains et la reservation de seances coach, avec disponibilites, confirmation, paiement et evaluation.
