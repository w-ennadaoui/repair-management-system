package dao.db;

import java.util.List;

import dao.entities.DemandeIntegration;

/** Opérations communes, plus la recherche propre aux demandes. */
public interface DemandeIntegrationDAO extends GenericDAO<DemandeIntegration, Long> {

    List<DemandeIntegration> findByProprietaire(long proprietaireId);
}
