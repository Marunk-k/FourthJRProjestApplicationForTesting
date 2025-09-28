package dao;

import org.hibernate.Session;

public interface BaseDao<T> {
    void save(Session session, T entity);
}
