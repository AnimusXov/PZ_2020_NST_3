package org.dao;

import java.util.List;
import java.util.Map;

public interface IDao<T> {

    T get(Class<T> cl, Integer id);

    T save(T object);

    void update(T object);

    void delete(T object);

    /** Runs an HQL select query and returns the result list. */
    List<T> list(String hql, Map<String, Object> params);

    /** Runs an HQL update/delete statement and returns the number of affected rows. */
    int executeUpdate(String hql, Map<String, Object> params);
}
