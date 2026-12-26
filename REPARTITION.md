# Plateforme de gestion et de suivi des réparations d’appareils informatiques

## Répartition du travail

Chaque membre réalise son module de bout en bout et teste ses trois couches. L’écran appelle le service, qui applique les règles métier et utilise les DAO pour accéder à MySQL. Aucun écran n’exécute de SQL.

| Responsable | Module | DAO | Services | Présentation |
| --- | --- | --- | --- | --- |
| Walid | Boutiques et demandes d’intégration | BoutiqueDAO, DemandeIntegrationDAO | BoutiqueService, IntegrationService | FormulaireBoutique, RechercheBoutique, ListeDemandes |
| Mehdi | Authentification et comptes des réparateurs | UtilisateurDAO, ReparateurDAO | AuthentificationService, ReparateurService | Connexion, ChangementMotDePasse, GestionReparateurs |
| Yassine | Clients, appareils et dossiers de réparation | ClientDAO, ReparationDAO, AppareilDAO | ReparationService, CodeSuiviService | FormulaireReparation, ListeReparations, DetailReparation |
| Anas | Caisse, commissions et statistiques | CaisseDAO, StatistiquesDAO | CaisseService, CommissionService | TableauDeBord, JournalCaisse, DetailCommissions |
| Ines | Suivi client et prêts entre réparateurs | SuiviDAO, PretDAO | SuiviService, PretService | SuiviClient, GestionPrets, FormulairePret |

## Organisation dans le dépôt

- Chaque personne crée ses propres classes dans les packages existants. Les entités vont dans `src/dao/entities`, les DAO dans `src/dao/db`, les services dans `src/service` et les écrans dans `src/presentation`.
- Chaque personne fournit le SQL de ses tables et les tests de ses règles métier. Pour consulter les données d’un autre module, réutiliser ses méthodes ou convenir ensemble des colonnes exposées.
- Walid coordonne la connexion JDBC commune et l’intégration dans la branche principale. Le dépôt GitHub et la configuration Docker existante servent de point de départ.
- Les références T01 à T15 sont des repères de planification. Le CSV propose une tâche Jira par couche et par personne. Lors de l’import, associer le nom du responsable au compte Jira correspondant.

## Tâches et critères de validation

### Walid — Boutiques et demandes d’intégration

Branche proposée `feature/boutiques` · Classes de données proposées `Boutique`, `DemandeIntegration`

- [ ] **T01 · DAO — Enregistrer les boutiques et les demandes**  
  La base refuse deux boutiques avec la même patente. Une recherche retrouve une boutique existante et chaque demande indique la boutique visée.
- [ ] **T02 · Service — Gérer la recherche et l’intégration**  
  Un candidat sans boutique peut déposer une demande sans créer de compte. Seul le propriétaire concerné peut accepter ou refuser. Une acceptation permet de passer à la création du compte par Mehdi.
- [ ] **T03 · Présentation — Créer les écrans de gestion des boutiques**  
  Le propriétaire crée sa boutique et traite les demandes. Le candidat peut rechercher une boutique et reçoit un message clair si la recherche est vide.

### Mehdi — Authentification et comptes des réparateurs

Branche proposée `feature/comptes` · Classes de données proposées `Utilisateur`, `Reparateur`

- [ ] **T04 · DAO — Enregistrer les comptes et les pourcentages**  
  Un identifiant est unique. Le compte conserve le rôle, le mot de passe haché et l’obligation de le changer. Chaque réparateur est rattaché à une boutique avec un taux.
- [ ] **T05 · Service — Contrôler les droits et la première connexion**  
  Seul le propriétaire de la boutique peut créer un compte réparateur et définir son taux entre 0 et 100 %. Le réparateur ne peut accéder aux fonctions métier qu’après avoir remplacé le mot de passe provisoire.
- [ ] **T06 · Présentation — Créer les écrans d’accès et de gestion des comptes**  
  La première connexion impose le changement de mot de passe. Le propriétaire peut créer un réparateur directement ou depuis une demande acceptée. Le réparateur ne voit aucun bouton de création de compte.

### Yassine — Clients, appareils et dossiers de réparation

Branche proposée `feature/reparations` · Classes de données proposées `Client`, `Reparation`, `Appareil`, `EtatAppareil`

- [ ] **T07 · DAO — Enregistrer un dossier avec ses appareils**  
  Un dossier relie un client, un réparateur et une boutique. Il contient au moins un appareil. Chaque appareil a un type, une cause de panne, un prix et un état. Le code de suivi est unique en base et appartient au dossier.
- [ ] **T08 · Service — Créer le dossier et gérer les changements d’état**  
  Un dossier avec deux appareils reçoit un seul code aléatoire. Les états sont indépendants. Un blocage précise le motif. La livraison et l’annulation appellent le service de caisse d’Anas dans la même transaction.
- [ ] **T09 · Présentation — Construire le formulaire de réparation et la liste des dossiers**  
  Le réparateur saisit le client, ajoute plusieurs appareils, modifie leurs états et retrouve le code à communiquer au client après enregistrement.

### Anas — Caisse, commissions et statistiques

Branche proposée `feature/finances` · Classes de données proposées `MouvementCaisse`, `Commission`

- [ ] **T10 · DAO — Enregistrer les mouvements et calculer les totaux**  
  Chaque mouvement est lié à un appareil. Les totaux sont filtrés par boutique, réparateur et période. Deux appareils du même dossier comptent pour un seul dossier dans les statistiques.
- [ ] **T11 · Service — Calculer les parts et traiter les annulations**  
  Le calcul utilise le taux convenu avec le propriétaire. Une annulation inverse une seule fois les montants déjà comptabilisés pour l’appareil. Sans encaissement préalable, elle ne crée aucun débit.
- [ ] **T12 · Présentation — Afficher le tableau de bord du propriétaire**  
  Pour sa boutique, le propriétaire voit par réparateur les dossiers, les appareils livrés, les encaissements nets, la part du réparateur et sa propre part. Une annulation actualise les totaux.

### Ines — Suivi client et prêts entre réparateurs

Branche proposée `feature/suivi-prets` · Classes de données proposées `SuiviAppareil`, `Pret`

- [ ] **T13 · DAO — Consulter un dossier par code et enregistrer les prêts**  
  La consultation renvoie seulement les appareils et les états du dossier correspondant au code. Un prêt conserve le prêteur, l’emprunteur, l’objet prêté, la date de prêt et la date de retour éventuelle.
- [ ] **T14 · Service — Gérer la consultation et le retour des prêts**  
  Un client sans compte consulte tous ses appareils avec un seul code. Un code inconnu ne révèle aucune donnée. Deux réparateurs distincts de la même boutique peuvent enregistrer un prêt et le clôturer une seule fois.
- [ ] **T15 · Présentation — Créer l’écran de suivi et le registre des prêts**  
  Le client saisit son code et voit une ligne par appareil sans données internes. Le réparateur retrouve les prêts en cours, en ajoute un et confirme son retour.

## Points de coordination

| Qui fournit la méthode | Qui l’utilise | Contrat proposé |
| --- | --- | --- |
| Walid | Mehdi | Après acceptation, transmettre l’identifiant de la boutique et les coordonnées du candidat au formulaire de création. Le propriétaire valide la création et choisit le taux. |
| Mehdi | Toute l’équipe | La session fournit l’identifiant de l’utilisateur, son rôle et la boutique active. Les services vérifient les droits sur cette boutique. |
| Mehdi | Anas | Fournir le taux du réparateur. Conserver le taux appliqué avec chaque commission pour qu’une modification future ne change pas les comptes passés. |
| Yassine | Ines | Partager le schéma des dossiers et des appareils. Yassine génère le code une seule fois. Ines lit les états actuels avec ce code, sans recopier les dossiers. |
| Anas | Yassine | Fournir les méthodes d’encaissement et d’annulation par appareil. Si une écriture en caisse échoue, annuler aussi le changement d’état. |

## Règles proposées à valider ensemble

- **États** — Un appareil démarre « En cours ». Le réparateur peut le signaler « Bloqué », le marquer « Terminé » puis « Livré », ou l’annuler. Une annulation de tout le dossier s’applique à chacun de ses appareils.
- **Caisse** — Pour la première version, la livraison déclenche l’encaissement. La part du réparateur est calculée sur le bénéfice, soit le prix facturé moins les frais directs saisis. Le propriétaire reçoit le reste du bénéfice. Utiliser `BigDecimal` pour les montants en Java.
- **Prêts** — Le découpage suppose des prêts de matériel entre réparateurs de la même boutique. Si les prêts concernent de l’argent, Ines garde le module et adapte les champs et les remboursements avec Anas.

## Scénario de démonstration à cinq

1. Walid crée une boutique, vérifie le refus d’une patente en double et accepte une demande d’intégration.
2. Mehdi crée le compte depuis l’espace propriétaire avec un taux de 30 %. Le réparateur change son mot de passe à la première connexion.
3. Yassine saisit un PC à 500 DH avec 100 DH de frais et une imprimante à 200 DH sans frais. Le système délivre un seul code. Le PC est livré et l’imprimante reste bloquée en attente d’une pièce.
4. Ines vérifie que le code affiche les deux états, puis enregistre le prêt et le retour d’un outil entre deux réparateurs.
5. Anas vérifie les 500 DH encaissés, les 400 DH de bénéfice, les 120 DH dus au réparateur et les 280 DH du propriétaire. Après livraison puis annulation de l’imprimante, les totaux reviennent à ces valeurs. Répéter l’annulation ne change rien.
