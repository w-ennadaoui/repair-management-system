package dao.db;

import java.util.List;

import dao.entities.Boutique;

/** Hérite des opérations communes et ajoute la requête propre aux boutiques. */
public class BoutiqueDAOImpl extends GenericDAOImpl<Boutique, Long> implements BoutiqueDAO {

    public BoutiqueDAOImpl() {
        super(Boutique.class);
    }

    @Override
    public List<Boutique> findByProprietaire(long proprietaireId) {
        return factory().fromTransaction(session -> session
                .createQuery("from Boutique b where b.proprietaireId = :id", Boutique.class)
                .setParameter("id", proprietaireId)
                .getResultList());
    }
}
