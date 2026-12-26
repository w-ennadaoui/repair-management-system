package dao.db;

import java.util.List;

import dao.entities.DemandeIntegration;

/** Hérite des opérations communes et ajoute la requête propre aux demandes. */
public class DemandeIntegrationDAOImpl extends GenericDAOImpl<DemandeIntegration, Long> implements DemandeIntegrationDAO {

    public DemandeIntegrationDAOImpl() {
        super(DemandeIntegration.class);
    }

    /** « join fetch » charge les demandes et leurs boutiques en une seule requête. */
    @Override
    public List<DemandeIntegration> findByProprietaire(long proprietaireId) {
        return factory().fromTransaction(session -> session
                .createQuery("from DemandeIntegration d join fetch d.boutique b "
                        + "where b.proprietaireId = :id order by d.dateDemande desc", DemandeIntegration.class)
                .setParameter("id", proprietaireId)
                .getResultList());
    }
}
