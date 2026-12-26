package service;

import java.util.List;
import java.util.Map;

import dao.entities.DemandeIntegration;
import dao.entities.StatutDemande;

/** Ce que l'on peut faire avec les demandes d'intégration. */
public interface IntegrationService {

    /** Envoi par un candidat, sans compte. */
    void envoyer(DemandeIntegration demande, Long boutiqueId);

    /** Demandes reçues par un propriétaire ; statut null = toutes. */
    List<DemandeIntegration> lister(long proprietaireId, StatutDemande statut);

    /** Nombre de demandes pour chaque statut. */
    Map<StatutDemande, Long> compterParStatut(long proprietaireId);

    /**
     * Aucun compte n'est créé ici. Mehdi récupère les candidats acceptés avec
     * lister(proprietaireId, StatutDemande.ACCEPTEE) pour créer leur compte.
     */
    void accepter(Long demandeId, long proprietaireId);

    /** @param motif facultatif */
    void refuser(Long demandeId, long proprietaireId, String motif);
}
