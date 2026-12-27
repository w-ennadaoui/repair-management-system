-- =====================================================================
-- Module Walid : données FICTIVES de démonstration (facultatif)
-- À exécuter après 01 et 02. Peut être relancé sans créer de doublons.
--
-- Un seul propriétaire, fictif : 9001. Ce numéro élevé évite de donner
-- ces boutiques à un vrai compte créé plus tard par Mehdi.
-- =====================================================================
SET NAMES utf8mb4;

INSERT INTO boutiques
    (nom, patente, adresse, ville, telephone, email, description, date_creation, proprietaire_id, statut)
VALUES
    ('Atlas Informatique', 'DEMO-RAB-001', '12 avenue de France, Agdal', 'Rabat', '0537000001',
     'atlas.rabat@example.com', 'Réparation d''ordinateurs portables et de bureau, récupération de données.', '2026-01-15', 9001, 'ACTIVE'),
    ('Casa Tech Réparation', 'DEMO-CAS-001', '45 boulevard Zerktouni', 'Casablanca', '0522000002',
     'casatech@example.com', 'Atelier spécialisé dans les cartes mères et la microsoudure.', '2026-02-03', 9001, 'ACTIVE'),
    ('Témara PC Services', 'DEMO-TEM-001', '8 avenue Hassan II', 'Témara', '0537000003',
     'temarapc@example.com', 'Dépannage, installation de systèmes et maintenance d''imprimantes.', '2026-03-20', 9001, 'INACTIVE'),
    ('Salé Micro', 'DEMO-SAL-001', '27 rue de la Liberté, Tabriquet', 'Salé', '0537000004',
     'salemicro@example.com', 'Réparation d''écrans, claviers et batteries de toutes marques.', '2026-04-11', 9001, 'ACTIVE'),
    ('Détroit Informatique', 'DEMO-TAN-001', '3 boulevard Pasteur', 'Tanger', '0539000005',
     'detroit.info@example.com', 'Maintenance de parcs informatiques et réseaux pour petites entreprises.', '2026-05-06', 9001, 'ACTIVE'),
    ('Ocre Digital', 'DEMO-MAR-001', '61 avenue Mohammed V, Guéliz', 'Marrakech', '0524000006',
     'ocredigital@example.com', 'Réparation de tablettes, consoles et ordinateurs portables.', '2026-06-18', 9001, 'ACTIVE')
-- Si la boutique existe déjà, elle est seulement rattachée au propriétaire unique.
ON DUPLICATE KEY UPDATE proprietaire_id = 9001;

-- Chaque demande retrouve sa boutique grâce à la patente.

INSERT INTO demandes_integration
    (nom, prenom, email, telephone, specialite, experience_annees, message_motivation,
     date_demande, boutique_id, statut, date_traitement, motif_refus)
SELECT 'Alaoui', 'Karim', 'karim.alaoui@example.com', '0600000001', 'Ordinateurs portables', 4,
       'Je maîtrise le diagnostic matériel et je cherche un atelier à Rabat.',
       '2026-09-10 10:30:00', b.id, 'EN_ATTENTE', NULL, NULL
FROM boutiques b
WHERE b.patente = 'DEMO-RAB-001'
  AND NOT EXISTS (SELECT 1 FROM demandes_integration d
                  WHERE d.boutique_id = b.id AND d.email = 'karim.alaoui@example.com');

INSERT INTO demandes_integration
    (nom, prenom, email, telephone, specialite, experience_annees, message_motivation,
     date_demande, boutique_id, statut, date_traitement, motif_refus)
SELECT 'Bennis', 'Salma', 'salma.bennis@example.com', '0600000002', 'Récupération de données', 6,
       'Je souhaite proposer un service de récupération de données dans votre boutique.',
       '2026-09-12 14:05:00', b.id, 'EN_ATTENTE', NULL, NULL
FROM boutiques b
WHERE b.patente = 'DEMO-RAB-001'
  AND NOT EXISTS (SELECT 1 FROM demandes_integration d
                  WHERE d.boutique_id = b.id AND d.email = 'salma.bennis@example.com');

INSERT INTO demandes_integration
    (nom, prenom, email, telephone, specialite, experience_annees, message_motivation,
     date_demande, boutique_id, statut, date_traitement, motif_refus)
SELECT 'Tazi', 'Omar', 'omar.tazi@example.com', '0600000003', 'Microsoudure', 8,
       'Huit ans de réparation de cartes mères, disponible immédiatement.',
       '2026-08-21 09:15:00', b.id, 'ACCEPTEE', '2026-08-23 11:00:00', NULL
FROM boutiques b
WHERE b.patente = 'DEMO-CAS-001'
  AND NOT EXISTS (SELECT 1 FROM demandes_integration d
                  WHERE d.boutique_id = b.id AND d.email = 'omar.tazi@example.com');

INSERT INTO demandes_integration
    (nom, prenom, email, telephone, specialite, experience_annees, message_motivation,
     date_demande, boutique_id, statut, date_traitement, motif_refus)
SELECT 'Idrissi', 'Nadia', 'nadia.idrissi@example.com', '0600000004', 'Imprimantes', 1,
       'Débutante motivée, je souhaite apprendre auprès de votre équipe.',
       '2026-08-25 16:40:00', b.id, 'REFUSEE', '2026-08-27 09:30:00', 'Nous recherchons un profil plus expérimenté.'
FROM boutiques b
WHERE b.patente = 'DEMO-CAS-001'
  AND NOT EXISTS (SELECT 1 FROM demandes_integration d
                  WHERE d.boutique_id = b.id AND d.email = 'nadia.idrissi@example.com');

INSERT INTO demandes_integration
    (nom, prenom, email, telephone, specialite, experience_annees, message_motivation,
     date_demande, boutique_id, statut, date_traitement, motif_refus)
SELECT 'Fassi', 'Youssef', 'youssef.fassi@example.com', '0600000005', 'Écrans et batteries', 3,
       'Je répare des écrans à domicile et je cherche un local à Salé.',
       '2026-09-14 11:20:00', b.id, 'EN_ATTENTE', NULL, NULL
FROM boutiques b
WHERE b.patente = 'DEMO-SAL-001'
  AND NOT EXISTS (SELECT 1 FROM demandes_integration d
                  WHERE d.boutique_id = b.id AND d.email = 'youssef.fassi@example.com');
