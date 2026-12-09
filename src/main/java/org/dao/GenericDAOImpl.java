package org.dao;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

public class GenericDAOImpl<T> implements IDao<T> {
    private final SessionFactory sessionFactory;

    public GenericDAOImpl(Class<T> cl, SessionFactory sessionFactory) {
        if (sessionFactory == null)
            throw new IllegalArgumentException("Session factory is null");
        this.sessionFactory = sessionFactory;
    }

    /**
     * Runs the given work inside a transaction of the current session.
     * The transaction is rolled back if the work throws.
     */
    private <R> R inTransaction(Function<Session, R> work) {
        Session session = sessionFactory.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            R result = work.apply(session);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            try {
                if (tx.isActive()) {
                    tx.rollback();
                }
            } catch (RuntimeException rollbackFailure) {
                e.addSuppressed(rollbackFailure);
            }
            throw e;
        }
    }

    @Override
    public T get(Class<T> cl, Integer id) {
        return inTransaction(session -> session.get(cl, id));
    }

    @Override
    public T save(T object) {
        return inTransaction(session -> {
            session.save(object);
            return object;
        });
    }

    @Override
    public void update(T object) {
        inTransaction(session -> {
            session.update(object);
            return null;
        });
    }

    @Override
    public void delete(T object) {
        inTransaction(session -> {
            session.delete(object);
            return null;
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<T> list(String hql, Map<String, Object> params) {
        return inTransaction(session -> {
            Query<T> query = session.createQuery(hql);
            bind(query, params);
            return query.list();
        });
    }

    @Override
    public int executeUpdate(String hql, Map<String, Object> params) {
        return inTransaction(session -> {
            Query<?> query = session.createQuery(hql);
            bind(query, params);
            return query.executeUpdate();
        });
    }

    private static void bind(Query<?> query, Map<String, Object> params) {
        if (params != null) {
            params.forEach(query::setParameter);
        }
    }
}
