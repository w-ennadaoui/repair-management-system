package dao.db;

import java.util.List;

import org.hibernate.SessionFactory;

/**
 * Opérations communes, écrites une seule fois avec Hibernate.
 *
 * inTransaction et fromTransaction sont des méthodes d'Hibernate : elles ouvrent
 * la session, font le commit (ou le rollback en cas d'erreur) puis la ferment.
 */
public abstract class GenericDAOImpl<T, ID> implements GenericDAO<T, ID> {

    private final Class<T> classe;

    protected GenericDAOImpl(Class<T> classe) {
        this.classe = classe;
    }

    protected SessionFactory factory() {
        return HibernateUtil.getSessionFactory();
    }

    @Override
    public void save(T entity) {
        factory().inTransaction(session -> session.persist(entity));
    }

    @Override
    public void update(T entity) {
        factory().inTransaction(session -> session.merge(entity));
    }

    @Override
    public void delete(T entity) {
        factory().inTransaction(session -> session.remove(session.merge(entity)));
    }

    @Override
    public T findById(ID id) {
        return factory().fromTransaction(session -> session.find(classe, id));
    }

    @Override
    public List<T> findAll() {
        return factory().fromTransaction(
                session -> session.createQuery("from " + classe.getName(), classe).getResultList());
    }
}
