-- =============================================================
-- V1 : Schéma initial Sporthub
-- Stratégie : JOINED inheritance pour la hiérarchie User
-- =============================================================

-- ─────────────── USERS (parent) ───────────────
CREATE TABLE IF NOT EXISTS users (
    id           BIGSERIAL PRIMARY KEY,
    nom          VARCHAR(255),
    prenom       VARCHAR(255),
    email        VARCHAR(255) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255),
    telephone    VARCHAR(255) NOT NULL UNIQUE,
    role         VARCHAR(50),
    actif        BOOLEAN NOT NULL DEFAULT TRUE,
    dtype        VARCHAR(31)
);

-- ─────────────── CLIENTS ───────────────
CREATE TABLE IF NOT EXISTS clients (
    id      BIGINT PRIMARY KEY REFERENCES users(id),
    adresse VARCHAR(255),
    ville   VARCHAR(255)
);

-- ─────────────── COACHS ───────────────
CREATE TABLE IF NOT EXISTS coachs (
    id           BIGINT PRIMARY KEY REFERENCES users(id),
    description  VARCHAR(255),
    experience   VARCHAR(255),
    tarif        DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    adresse_salle VARCHAR(255),
    latitude     DOUBLE PRECISION,
    longitude    DOUBLE PRECISION,
    note_moyenne DOUBLE PRECISION DEFAULT 0.0,
    image_url    VARCHAR(255)
);

-- ─────────────── GESTIONNAIRES ───────────────
CREATE TABLE IF NOT EXISTS gestionnaires (
    id     BIGINT PRIMARY KEY REFERENCES users(id),
    valide BOOLEAN DEFAULT FALSE
);

-- ─────────────── ADMINS ───────────────
CREATE TABLE IF NOT EXISTS admins (
    id        BIGINT PRIMARY KEY REFERENCES users(id),
    matricule VARCHAR(255)
);

-- ─────────────── TERRAINS ───────────────
CREATE TABLE IF NOT EXISTS terrains (
    id              BIGSERIAL PRIMARY KEY,
    nom             VARCHAR(255) NOT NULL,
    localisation    VARCHAR(255) NOT NULL,
    latitude        DOUBLE PRECISION,
    longitude       DOUBLE PRECISION,
    type            VARCHAR(50),
    prix_heure      DOUBLE PRECISION,
    note_moyenne    DOUBLE PRECISION DEFAULT 0.0,
    description     VARCHAR(1000),
    image_url       VARCHAR(1000),
    gestionnaire_id BIGINT REFERENCES gestionnaires(id)
);

-- ─────────────── TERRAIN PHOTOS ───────────────
CREATE TABLE IF NOT EXISTS terrain_photos (
    id         BIGSERIAL PRIMARY KEY,
    url        VARCHAR(2000) NOT NULL,
    public_id  VARCHAR(500),
    is_primary BOOLEAN DEFAULT FALSE,
    terrain_id BIGINT REFERENCES terrains(id)
);

-- ─────────────── DISPONIBILITES (terrain) ───────────────
CREATE TABLE IF NOT EXISTS disponibilites (
    id           BIGSERIAL PRIMARY KEY,
    jour_semaine VARCHAR(50),
    heure_debut  TIME,
    heure_fin    TIME,
    date_debut   DATE,
    date_fin     DATE,
    statut       VARCHAR(50),
    terrain_id   BIGINT REFERENCES terrains(id),
    coach_id     BIGINT REFERENCES coachs(id)
);

-- ─────────────── DISPONIBILITES COACH ───────────────
CREATE TABLE IF NOT EXISTS disponibilites_coach (
    id           BIGSERIAL PRIMARY KEY,
    jour_semaine VARCHAR(50),
    date_debut   DATE,
    date_fin     DATE,
    heure_debut  TIME,
    heure_fin    TIME,
    statut       VARCHAR(50),
    coach_id     BIGINT REFERENCES coachs(id)
);

-- ─────────────── RESERVATIONS ───────────────
CREATE TABLE IF NOT EXISTS reservations (
    id                 BIGSERIAL PRIMARY KEY,
    date_reservation   DATE,
    heure_debut        TIME,
    heure_fin          TIME,
    montant_total      DOUBLE PRECISION,
    statut             VARCHAR(50),
    paiement_effectue  BOOLEAN DEFAULT FALSE,
    client_id          BIGINT REFERENCES clients(id),
    terrain_id         BIGINT REFERENCES terrains(id),
    disponibilite_id   BIGINT REFERENCES disponibilites(id)
);

-- ─────────────── SEANCES COACH ───────────────
CREATE TABLE IF NOT EXISTS seances_coach (
    id                      BIGSERIAL PRIMARY KEY,
    date_seance             DATE,
    heure_debut             TIME,
    heure_fin               TIME,
    montant                 DOUBLE PRECISION,
    statut                  VARCHAR(50),
    paiement_effectue       BOOLEAN DEFAULT FALSE,
    client_id               BIGINT REFERENCES clients(id),
    coach_id                BIGINT REFERENCES coachs(id),
    disponibilite_coach_id  BIGINT REFERENCES disponibilites_coach(id)
);

-- ─────────────── PAIEMENTS ───────────────
CREATE TABLE IF NOT EXISTS paiements (
    id              BIGSERIAL PRIMARY KEY,
    montant         DOUBLE PRECISION,
    transaction_id  VARCHAR(255),
    payment_url     VARCHAR(255),
    date_paiement   TIMESTAMP,
    methode         VARCHAR(50),
    statut          VARCHAR(50),
    reservation_id  BIGINT REFERENCES reservations(id),
    seance_coach_id BIGINT REFERENCES seances_coach(id)
);

-- ─────────────── EVALUATIONS ───────────────
CREATE TABLE IF NOT EXISTS evaluations (
    id               BIGSERIAL PRIMARY KEY,
    note             INTEGER,
    date_evaluation  TIMESTAMP,
    client_id        BIGINT REFERENCES clients(id),
    terrain_id       BIGINT REFERENCES terrains(id),
    coach_id         BIGINT REFERENCES coachs(id),
    reservation_id   BIGINT REFERENCES reservations(id),
    seance_id        BIGINT REFERENCES seances_coach(id)
);

-- ─────────────── EVALUATION CRITERES (ElementCollection) ───────────────
CREATE TABLE IF NOT EXISTS evaluation_criteres (
    evaluation_id BIGINT REFERENCES evaluations(id),
    critere       VARCHAR(100)
);
