package dao.db;

import java.time.LocalDateTime;
import java.util.List;

import dao.entities.DemandeIntegration;
import dao.entities.StatutDemande;

/** Opérations communes héritées, plus les requêtes propres aux demandes. */
public class DemandeIntegrationDAO extends GenericDAO<DemandeIntegration, Long> {

    public DemandeIntegrationDAO() {
        super(DemandeIntegration.class);
    }

    /** « join fetch » charge les demandes et leur boutique en une seule requête. */
    public List<DemandeIntegration> trouverParProprietaire(long proprietaireId) {
        return executer(session -> session
                .createQuery("from DemandeIntegration d join fetch d.boutique b where b.proprietaireId = :id",
                        DemandeIntegration.class)
                .setParameter("id", proprietaireId)
                .getResultList());
    }

    /**
     * Enregistre la décision seulement si la demande est encore en attente :
     * deux décisions ne peuvent donc pas s'appliquer à la même demande.
     *
     * @return false si la demande avait déjà été traitée
     */
    public boolean traiter(Long id, StatutDemande decision, String motif) {
        return executer(session -> session
                .createMutationQuery("update DemandeIntegration d set d.statut = :decision, "
                        + "d.motifRefus = :motif, d.dateTraitement = :date "
                        + "where d.id = :id and d.statut = :attente")
                .setParameter("decision", decision)
                .setParameter("motif", motif)
                .setParameter("date", LocalDateTime.now().withNano(0))
                .setParameter("id", id)
                .setParameter("attente", StatutDemande.EN_ATTENTE)
                .executeUpdate()) == 1;
    }
}
