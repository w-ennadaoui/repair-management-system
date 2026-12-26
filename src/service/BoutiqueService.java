package service;

import java.util.List;
import java.util.Map;

import dao.entities.Boutique;
import dao.entities.StatutBoutique;

/** Ce que l'on peut faire avec les boutiques. proprietaireId viendra de la session de Mehdi. */
public interface BoutiqueService {

    void creer(Boutique boutique, long proprietaireId);

    void modifier(Boutique boutique, long proprietaireId);

    /** Un propriétaire ne peut consulter que ses propres boutiques. */
    Boutique consulter(Long id, long proprietaireId);

    /** Un critère vide ou null est ignoré. */
    List<Boutique> rechercher(long proprietaireId, String nom, String ville, StatutBoutique statut);

    /** Active une boutique inactive, ou l'inverse. Désactiver est la suppression logique. */
    void changerStatut(Long id, long proprietaireId);

    /** Refusée si la boutique a déjà reçu des demandes. */
    void supprimer(Long id, long proprietaireId);

    /** Nombre de boutiques pour chaque statut. */
    Map<StatutBoutique, Long> compterParStatut(long proprietaireId);

    /** Recherche des candidats : boutiques actives uniquement. */
    List<Boutique> rechercherPubliques(String nom, String ville);
}
