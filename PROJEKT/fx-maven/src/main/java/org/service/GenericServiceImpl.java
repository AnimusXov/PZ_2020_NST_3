package org.service;

import org.dao.GenericDAOImpl;
import org.dao.IDao;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Map;

public class GenericServiceImpl<T> implements IGenericService<T> {
    private final IDao<T> dao;
    private final Class<T> cl;

    public GenericServiceImpl(Class<T> cl, SessionFactory sessionFactory) {
        this(cl, new GenericDAOImpl<>(cl, sessionFactory));
    }

    public GenericServiceImpl(Class<T> cl, IDao<T> dao) {
        this.cl = cl;
        this.dao = dao;
    }

    @Override
    public T get(Class<T> cl, Integer id) {
        return dao.get(cl, id);
    }

    @Override
    public T save(T object) {
        return dao.save(object);
    }

    @Override
    public void update(T object) {
        dao.update(object);
    }

    @Override
    public void delete(T object) {
        dao.delete(object);
    }

    @Override
    public List<T> list(String hql, Map<String, Object> params) {
        return dao.list(hql, params);
    }

    @Override
    public int executeUpdate(String hql, Map<String, Object> params) {
        return dao.executeUpdate(hql, params);
    }

    @Override
    public List<T> getAll() {
        return list("from " + cl.getName(), null);
    }

    @Override
    public int deleteAll() {
        return executeUpdate("delete from " + cl.getName(), null);
    }
}
