package dao.db;

import java.util.List;

import dao.entities.Boutique;

/** Opérations communes héritées, plus les requêtes propres aux boutiques. */
public class BoutiqueDAO extends GenericDAO<Boutique, Long> {

    public BoutiqueDAO() {
        super(Boutique.class);
    }

    /** « join fetch » charge aussi les demandes de chaque boutique, en une seule requête. */
    public List<Boutique> trouverParProprietaire(long proprietaireId) {
        return executer(session -> session
                .createQuery("from Boutique b left join fetch b.demandes where b.proprietaireId = :id", Boutique.class)
                .setParameter("id", proprietaireId)
                .getResultList());
    }

    /** Retourne null si aucune boutique ne porte cette patente. */
    public Boutique trouverParPatente(String patente) {
        return executer(session -> session
                .createQuery("from Boutique b where b.patente = :patente", Boutique.class)
                .setParameter("patente", patente)
                .uniqueResult());
    }
}
