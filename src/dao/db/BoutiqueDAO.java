package dao.db;

import java.util.List;

import dao.entities.Boutique;

/** Opérations communes, plus la recherche propre aux boutiques. */
public interface BoutiqueDAO extends GenericDAO<Boutique, Long> {

    List<Boutique> findByProprietaire(long proprietaireId);
}
