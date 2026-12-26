package dao.db;

import java.util.List;

/**
 * Contrat commun à tous les DAO.
 *
 * @param <T>  type de l'entité, par exemple Boutique
 * @param <ID> type de son identifiant, par exemple Long
 */
public interface GenericDAO<T, ID> {

    void save(T entity);

    void update(T entity);

    void delete(T entity);

    /** Retourne null si l'identifiant n'existe pas. */
    T findById(ID id);

    List<T> findAll();
}
