-- =====================================================================
-- Module Walid : table des demandes d'intégration (MySQL 8.0)
-- À exécuter après 01_boutiques.sql, dans la base repair_db.
-- Ce script ne supprime rien et peut être relancé sans danger.
-- =====================================================================
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS demandes_integration (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    nom                VARCHAR(80)  NOT NULL,
    prenom             VARCHAR(80)  NOT NULL,
    email              VARCHAR(150) NOT NULL,
    telephone          VARCHAR(20)  NOT NULL,
    specialite         VARCHAR(120) NOT NULL,
    experience_annees  INT          NOT NULL DEFAULT 0,
    message_motivation TEXT         NOT NULL,
    date_demande       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    boutique_id        BIGINT       NOT NULL,
    statut             ENUM('EN_ATTENTE', 'ACCEPTEE', 'REFUSEE') NOT NULL DEFAULT 'EN_ATTENTE',
    date_traitement    DATETIME     NULL,
    motif_refus        VARCHAR(500) NULL,

    -- Colonne calculée par MySQL : elle contient l'email tant que la demande
    -- est en attente, puis NULL. Une contrainte UNIQUE ignore les NULL : elle
    -- interdit donc deux demandes EN ATTENTE du même candidat pour la même
    -- boutique, mais autorise une nouvelle demande après un traitement.
    email_en_attente   VARCHAR(150)
        GENERATED ALWAYS AS (IF(statut = 'EN_ATTENTE', email, NULL)) VIRTUAL,

    CONSTRAINT pk_demandes_integration PRIMARY KEY (id),
    CONSTRAINT uk_demande_en_attente UNIQUE (boutique_id, email_en_attente),
    CONSTRAINT ck_demande_experience CHECK (experience_annees >= 0),
    -- RESTRICT : une boutique qui a reçu des demandes ne peut pas être
    -- supprimée, ce qui préserve l'historique.
    CONSTRAINT fk_demandes_boutique FOREIGN KEY (boutique_id)
        REFERENCES boutiques (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_demandes_boutique_statut (boutique_id, statut),
    INDEX idx_demandes_date (date_demande)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
