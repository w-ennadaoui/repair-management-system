package service;

import java.util.List;

import dao.entities.Boutique;
import dao.entities.StatutBoutique;

/**
 * Contrat de gestion des boutiques, utilisable par les autres modules.
 * proprietaireId doit venir de la session de connexion de Mehdi.
 */
public interface IBoutiqueService {

    void creer(Boutique boutique, long proprietaireId);

    void modifier(Boutique boutique, long proprietaireId);

    /** Une boutique inactive reste enregistrée, mais les candidats ne la voient plus. */
    void changerStatut(Long id, long proprietaireId);

    /** Refusé si la boutique a déjà reçu des demandes. */
    void supprimer(Long id, long proprietaireId);

    /** Retourne la boutique seulement si elle appartient à ce propriétaire. */
    Boutique consulter(Long id, long proprietaireId);

    /** Boutiques d'un propriétaire, triées par nom. Un critère vide ou null est ignoré. */
    List<Boutique> rechercher(long proprietaireId, String nom, String ville, StatutBoutique statut);

    /** Recherche ouverte à tous : boutiques actives uniquement. */
    List<Boutique> rechercherActives(String nom, String ville);

    /** Retourne null si la patente n'existe pas. */
    Boutique trouverParPatente(String patente);
}
