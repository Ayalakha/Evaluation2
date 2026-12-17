package ma.projet.dao;

import java.util.List;
import java.util.function.Consumer;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.projet.util.HibernateUtil;

/**
 * Implémentation générique du CRUD de {@link IDao}, réutilisée par tous les services.
 */
public abstract class AbstractDao<T> implements IDao<T> {

    private final Class<T> entityClass;

    protected AbstractDao(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected Session openSession() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public boolean create(T o) {
        return inTransaction(s -> s.save(o));
    }

    @Override
    public boolean update(T o) {
        return inTransaction(s -> s.update(o));
    }

    @Override
    public boolean delete(T o) {
        return inTransaction(s -> s.delete(o));
    }

    @Override
    public T findById(int id) {
        try (Session s = openSession()) {
            return s.get(entityClass, id);
        }
    }

    @Override
    public List<T> findAll() {
        try (Session s = openSession()) {
            return s.createQuery("select e from " + entityClass.getSimpleName() + " e", entityClass).getResultList();
        }
    }

    private boolean inTransaction(Consumer<Session> action) {
        Session s = openSession();
        Transaction tx = null;
        try {
            tx = s.beginTransaction();
            action.accept(s);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Erreur Hibernate : " + e.getMessage());
            return false;
        } finally {
            s.close();
        }
    }
}
