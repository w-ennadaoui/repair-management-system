package service;

import java.util.List;
import java.util.Map;

import dao.entities.DemandeIntegration;
import dao.entities.StatutDemande;

/** Contrat de gestion des demandes d'intégration. */
public interface IIntegrationService {

    /** Dépôt par un candidat, sans compte. */
    void deposer(DemandeIntegration demande, Long boutiqueId);

    /** Demandes reçues par un propriétaire, les plus récentes d'abord ; statut null = toutes. */
    List<DemandeIntegration> lister(long proprietaireId, StatutDemande statut);

    /** Nombre de demandes en attente, acceptées et refusées. */
    Map<StatutDemande, Long> compterParStatut(long proprietaireId);

    void accepter(Long demandeId, long proprietaireId);

    /** @param motif facultatif */
    void refuser(Long demandeId, long proprietaireId, String motif);

    /**
     * Point d'intégration avec Mehdi : retourne la demande si elle est acceptée,
     * pour préremplir le compte réparateur. Aucun compte n'est créé ici.
     */
    DemandeIntegration trouverCandidatAccepte(Long demandeId, long proprietaireId);
}
