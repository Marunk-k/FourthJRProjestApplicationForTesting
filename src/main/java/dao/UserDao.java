package dao;

import entity.User;
import org.hibernate.Session;

public class UserDao implements BaseDao<User> {

    public User findByLogin(Session session, String login) {
        return session.createQuery("FROM User u WHERE u.login = :login", User.class)
                .setParameter("login", login)
                .uniqueResult();
    }

    public void save(Session session, User user) {
        session.persist(user);
    }
}
