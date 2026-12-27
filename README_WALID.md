# Module Boutiques et demandes d'intégration (Walid)

Application Java Swing avec Hibernate et MySQL. Projet Eclipse, sans Maven ni Gradle.

## 1. Lancer le projet dans Eclipse

1. Ouvrir Docker Desktop et attendre qu'il soit prêt.
2. Double-cliquer sur `installer-base.bat`, à la racine du projet. **Une seule fois par PC.** Il démarre MySQL, crée `config/db.properties` et importe `sql/01`, `02` et `03`. Le relancer n'efface rien.
3. Clic droit sur le projet > **Refresh**, puis **Project > Clean**. Lombok doit être installé dans Eclipse.
4. Clic droit sur `src/Main.java` > **Run As > Java Application**.

Sans Windows : lancer `docker compose up -d`, copier `config/db.properties.example` en `config/db.properties`, le compléter, puis importer les trois scripts dans la base `repair_db` avec phpMyAdmin (http://localhost:8081).

Ne pas importer `sql/04` maintenant : il attend la table des propriétaires de Mehdi.

## 2. Rôle de chaque classe

```
Écran Swing  →  Service (règles métier)  →  DAO (Hibernate)  →  MySQL
```

| Classe | Rôle |
| --- | --- |
| `Main` | Démarre l'application |
| **dao.entities** | |
| `Boutique` | Table `boutiques`. `@OneToMany` vers ses demandes |
| `DemandeIntegration` | Table `demandes_integration`. `@ManyToOne` vers sa boutique |
| `StatutBoutique`, `StatutDemande` | Valeurs possibles des statuts |
| **dao.db** | |
| `HibernateUtil` | Crée l'unique `SessionFactory` |
| `IGenericDAO<T, ID>` | Interface : opérations communes |
| `GenericDAO<T, ID>` | Écrit ces opérations une seule fois, avec les transactions |
| `BoutiqueDAO` | Ajoute la recherche par propriétaire et par patente |
| `DemandeIntegrationDAO` | Ajoute la recherche par propriétaire et l'enregistrement d'une décision |
| **service** | |
| `IBoutiqueService`, `IIntegrationService` | Interfaces : ce que les écrans et les autres modules peuvent appeler |
| `BoutiqueService`, `IntegrationService` | Règles métier |
| `Validation` | Vérifie les champs saisis |
| `ServiceException` | Erreur avec un message destiné à l'utilisateur |
| `TestModuleBoutiques` | Tests automatiques |
| **presentation** | |
| `Theme` | Couleurs et styles FlatLaf, en mode clair ou sombre. Le choix est mémorisé |
| `EcranDemarrage` | Fenêtre affichée pendant la connexion à MySQL |
| `MainBoutique` | Fenêtre avec le menu et les trois écrans |
| `EcranModule` | Classe mère des écrans : titre, tableau, boutons, messages |
| `CarteStatistique`, `RenduCellule`, `Icone` | Cartes de chiffres, pastilles de statut, icônes dessinées en Java |
| `ListeBoutiques`, `FormulaireBoutique` | Gestion des boutiques du propriétaire |
| `ListeDemandes` | Consultation, acceptation et refus |
| `RechercheBoutique`, `FormulaireDemande` | Recherche et dépôt d'une demande, sans compte |

Diagramme : `docs/uml/Module_boutiques_classes.png`

## 3. Notions Java utilisées

| Notion | Exemple |
| --- | --- |
| Hibernate | Les annotations relient les classes aux tables. `GenericDAO.executer` fait le commit, ou le rollback en cas d'erreur |
| Interfaces | `IBoutiqueService service = new BoutiqueService();` : l'écran ne dépend que du contrat |
| Généricité | `BoutiqueDAO extends GenericDAO<Boutique, Long>` : `T` devient `Boutique`, `ID` devient `Long` |
| Héritage | Les trois écrans héritent de `EcranModule`, les deux DAO de `GenericDAO` |
| Polymorphisme | `MainBoutique` appelle `actualiser()` sans savoir quel écran est ouvert |
| Encapsulation | Attributs `private`, getters et setters générés par Lombok |
| Builder | `Boutique.builder().nom("...").ville("...").build()` : généré par Lombok (`@Builder`), chaque valeur est nommée |
| Streams | `filter` et `sorted` dans `BoutiqueService.filtrer`, `count` dans `Boutique.compterDemandesEnAttente`, `collect` dans `IntegrationService.compterParStatut`, `map` dans les tests |

Deux questions possibles à l'oral :

- **Pourquoi `join fetch` ?** La liste des demandes est chargée seulement si on la demande (*lazy*). Sans `join fetch`, la lire après la fermeture de la session provoque une `LazyInitializationException`.
- **Pourquoi vérifier la patente deux fois ?** Le service donne un message clair. La contrainte `UNIQUE` de MySQL protège si deux créations arrivent au même moment.

## 4. Bibliothèques (`lib/`)

| Fichier | Utilité |
| --- | --- |
| `mysql-connector-java-8.0.28.jar` | Pilote MySQL, déjà présent |
| `lombok.jar` | Getters et setters, déjà présent |
| `flatlaf-3.8.jar` | Apparence moderne de Swing (licence Apache 2.0) |
| `hibernate/hibernate-core-7.4.18.Final.jar` | Hibernate |
| `hibernate/jakarta.persistence-api-3.2.0.jar` | Annotations `@Entity`, `@Id`... |
| `hibernate/jakarta.transaction-api-2.0.1.jar` | Transactions |
| `hibernate/hibernate-models-1.1.2.jar` | Lecture des entités par Hibernate |
| `hibernate/byte-buddy-1.18.14.jar` | Classes générées par Hibernate |
| `hibernate/antlr4-runtime-4.13.2.jar` | Analyse des requêtes HQL |
| `hibernate/jboss-logging-3.6.1.Final.jar` | Messages dans la console |
| `hibernate/jakarta.inject-api-2.0.1.jar` | Dépendance de Hibernate |
| `hibernate/jakarta.xml.bind-api-4.0.4.jar`, `jaxb-runtime-4.0.7.jar`, `jaxb-core-4.0.7.jar`, `txw2-4.0.7.jar`, `istack-commons-runtime-4.1.2.jar`, `jakarta.activation-api-2.1.4.jar`, `angus-activation-2.0.3.jar` | Lecture des fichiers XML (JAXB et ses dépendances) |

Tous ces fichiers sont déclarés dans `.classpath` : il n'y a rien à ajouter à la main dans Eclipse.

## 5. Tests

Résultats du 26 décembre 2026, sur un MySQL 8 séparé :

| Test demandé | Résultat |
| --- | --- |
| Création d'une boutique | Réussi |
| Refus d'une patente déjà utilisée | Réussi (service et contrainte MySQL) |
| Recherche d'une boutique | Réussi (nom, ville, patente) |
| Dépôt d'une demande sans compte | Réussi |
| Consultation par le propriétaire concerné | Réussi |
| Acceptation et refus | Réussi |
| Demande d'une autre boutique | Refusée, comme prévu |
| Données après redémarrage de l'application et de MySQL | Conservées |

`TestModuleBoutiques` : 28 vérifications réussies sur 28. Écrans, pilotés par un programme : 12 sur 12.

Pour relancer `TestModuleBoutiques`, il faut une base dont le nom finit par `_test`, avec les scripts 01 et 02. Définir `REPAIR_DB_URL`, `REPAIR_DB_USER` et `REPAIR_DB_PASSWORD` dans **Run Configurations > Environment**. Le programme refuse de démarrer sur une autre base.

## 6. À transmettre à l'équipe

**Tous**
- Ajouter une ligne `<mapping class="..."/>` par entité dans `resources/hibernate.cfg.xml`.
- Créer un DAO : `class ClientDAO extends GenericDAO<Client, Long>`.
- Fournir le script SQL de ses tables : Hibernate les vérifie au démarrage mais ne les crée pas.
- Identifiant d'une boutique : `boutique.getId()`, ou `new BoutiqueService().trouverParPatente(patente)`.

**Mehdi**
- Après la connexion : `new MainBoutique(idProprietaire).setVisible(true)`. Appeler `Theme.installer()` une fois au démarrage, avant la première fenêtre (déjà fait dans `Main`). Remplacer alors l'identifiant fictif 9001 de `Main`.
- Pour créer un compte : `new IntegrationService().trouverCandidatAccepte(idDemande, idProprietaire)` retourne le nom, l'email, le téléphone et la boutique du candidat.
- `RechercheBoutique` doit être accessible sans connexion.
- `proprietaireId` deviendra un `@ManyToOne` vers son entité.

**À décider ensemble**
- Le nom de la table des propriétaires, nécessaire pour `sql/04`.
- Qui évite de créer deux comptes pour la même demande acceptée. Proposition : le module de Mehdi, avec un email unique.
