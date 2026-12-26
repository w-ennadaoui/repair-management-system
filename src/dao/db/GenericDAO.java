package dao.db;

import java.util.List;
import java.util.function.Function;

import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 * Opérations communes, écrites une seule fois avec Hibernate.
 * Chaque DAO en hérite et précise son entité.
 */
public abstract class GenericDAO<T, ID> implements IGenericDAO<T, ID> {

    private final Class<T> classe;

    protected GenericDAO(Class<T> classe) {
        this.classe = classe;
    }

    @Override
    public void ajouter(T entite) {
        executer(session -> {
            session.persist(entite);
            return null;
        });
    }

    @Override
    public void modifier(T entite) {
        executer(session -> session.merge(entite));
    }

    @Override
    public void supprimer(T entite) {
        executer(session -> {
            session.remove(session.merge(entite));
            return null;
        });
    }

    @Override
    public T trouverParId(ID id) {
        return executer(session -> session.find(classe, id));
    }

    @Override
    public List<T> lister() {
        return executer(session -> session.createQuery("from " + classe.getName(), classe).getResultList());
    }

    /**
     * Exécute une opération dans une transaction : commit si tout va bien,
     * rollback en cas d'erreur. La session est toujours fermée à la fin.
     */
    protected <R> R executer(Function<Session, R> operation) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                R resultat = operation.apply(session);
                transaction.commit();
                return resultat;
            } catch (RuntimeException e) {
                transaction.rollback();
                throw e;
            }
        }
    }
}
