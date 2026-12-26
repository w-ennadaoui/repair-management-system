# Module Boutiques et demandes d'intégration (Walid)

Java, Hibernate 7.4, MySQL 8, Swing. Projet Eclipse sans Maven.

## Lancer

1. `docker compose up -d`
2. Dans phpMyAdmin (http://localhost:8081), choisir la base **repair_db** et importer `sql/01`, `sql/02` puis `sql/03` (données fictives). Ne pas exécuter `sql/04` avant que la table des propriétaires de Mehdi existe.
3. Copier `config/db.properties.example` en `config/db.properties` et le compléter.
4. Dans Eclipse (avec Lombok) : clic droit sur le projet > **Refresh**, puis **Project > Clean**.
5. Lancer `src/presentation/MainBoutique.java`.

## Les classes

```
Écran Swing  →  Service (règles)  →  DAO (Hibernate)  →  MySQL
```

| Package | Classes |
| --- | --- |
| `dao.entities` | `Boutique`, `DemandeIntegration`, `StatutBoutique`, `StatutDemande` |
| `dao.db` | Interfaces `GenericDAO`, `BoutiqueDAO`, `DemandeIntegrationDAO`, leurs classes `...Impl`, et `HibernateUtil` |
| `service` | Interfaces `BoutiqueService`, `IntegrationService`, leurs classes `...Impl`, `Validation`, `ServiceException`, `TestModuleBoutiques` |
| `presentation` | `MainBoutique`, `ListeBoutiques`, `FormulaireBoutique`, `ListeDemandes`, `RechercheBoutique` |

Diagramme : `docs/uml/Module_boutiques_classes.png`

## Les quatre notions à expliquer

### 1. Hibernate

Hibernate relie une classe Java à une table. On n'écrit plus de SQL ni de `ResultSet`.

- `@Entity`, `@Table`, `@Column` : la classe `Boutique` correspond à la table `boutiques`.
- `@ManyToOne` : plusieurs demandes concernent une boutique (colonne `boutique_id`).
- `SessionFactory` : créée une seule fois dans `HibernateUtil`, à partir de `hibernate.cfg.xml`.
- `inTransaction` / `fromTransaction` : ouvrent la session, font le **commit**, ou le **rollback** en cas d'erreur, puis ferment la session. `fromTransaction` retourne en plus un résultat.
- `:id` : paramètre nommé. On ne concatène jamais une saisie dans une requête.
- `join fetch` : charge les demandes et leurs boutiques en une seule requête.

### 2. Généricité

`GenericDAO<T, ID>` déclare `save`, `update`, `delete`, `findById` et `findAll`. `GenericDAOImpl<T, ID>` les écrit une seule fois pour toutes les entités.

```java
public interface BoutiqueDAO extends GenericDAO<Boutique, Long> { ... }
public class BoutiqueDAOImpl extends GenericDAOImpl<Boutique, Long> implements BoutiqueDAO { ... }
```

`T` devient `Boutique` et `ID` devient `Long`. Un autre membre peut créer son DAO de la même façon.

### 3. Interfaces

L'interface dit **quoi** faire, la classe `Impl` dit **comment**.

```java
private final BoutiqueService service = new BoutiqueServiceImpl();
```

L'écran ne connaît que `BoutiqueService`. On peut changer l'implémentation sans modifier le reste du code : c'est le polymorphisme.

### 4. Stream API

| Méthode | Où | Rôle |
| --- | --- | --- |
| `filter` | `BoutiqueServiceImpl.filtrer` | Garder les boutiques qui correspondent aux critères |
| `sorted` | `BoutiqueServiceImpl.filtrer` | Trier par nom |
| `toList` | `BoutiqueServiceImpl.filtrer` | Obtenir la liste finale |
| `collect`, `groupingBy`, `counting` | `compterParStatut` | Compter par statut |

## Règles métier

- **Patente unique** : contrainte `UNIQUE` de MySQL, traduite en message clair.
- **Accès** : chaque méthode vérifie que la boutique appartient au propriétaire.
- **Suppression logique** : désactiver une boutique la retire de la recherche publique. Une boutique qui a reçu des demandes ne peut pas être supprimée.
- **Une seule demande en attente** par candidat et par boutique.

## Pour Mehdi

- Ouvrir l'espace : `new MainBoutique(idProprietaire).setVisible(true)`
- Récupérer les candidats acceptés : `new IntegrationServiceImpl().lister(idProprietaire, StatutDemande.ACCEPTEE)`
- Quand l'entité `Proprietaire` existera, `proprietaireId` deviendra un `@ManyToOne` avec `@JoinColumn(name = "proprietaire_id")`.

## Tests

`service/TestModuleBoutiques` : 22 tests réussis sur 22 (26 décembre 2026). Il refuse de démarrer si le nom de la base ne finit pas par `_test`. Définir `REPAIR_DB_URL`, `REPAIR_DB_USER` et `REPAIR_DB_PASSWORD` dans **Run Configurations > Environment**.
