-- =====================================================================
-- Module Walid : table des boutiques (MySQL 8.0)
-- Sélectionner la base repair_db avant d'exécuter ce script.
-- Ce script ne supprime rien et peut être relancé sans danger.
-- =====================================================================
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS boutiques (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nom             VARCHAR(100) NOT NULL,
    patente         VARCHAR(30)  NOT NULL,
    adresse         VARCHAR(255) NOT NULL,
    ville           VARCHAR(80)  NOT NULL,
    telephone       VARCHAR(20)  NOT NULL,
    email           VARCHAR(150) NOT NULL,
    description     TEXT         NULL,
    date_creation   DATE         NOT NULL DEFAULT (CURRENT_DATE),
    -- Identifiant du propriétaire. La clé étrangère sera ajoutée avec
    -- 04_cle_etrangere_proprietaire.sql quand la table de Mehdi existera.
    proprietaire_id BIGINT       NOT NULL,
    statut          ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT pk_boutiques PRIMARY KEY (id),
    CONSTRAINT uk_boutiques_patente UNIQUE (patente),
    INDEX idx_boutiques_proprietaire (proprietaire_id, statut),
    INDEX idx_boutiques_statut_ville (statut, ville),
    INDEX idx_boutiques_nom (nom)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
