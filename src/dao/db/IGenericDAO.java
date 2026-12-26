package dao.db;

import java.util.List;

/**
 * Contrat commun à tous les DAO.
 *
 * @param <T>  type de l'entité, par exemple Boutique
 * @param <ID> type de son identifiant, par exemple Long
 */
public interface IGenericDAO<T, ID> {

    void ajouter(T entite);

    void modifier(T entite);

    void supprimer(T entite);

    /** Retourne null si l'identifiant n'existe pas. */
    T trouverParId(ID id);

    List<T> lister();
}
