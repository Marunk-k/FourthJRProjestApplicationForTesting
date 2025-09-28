package dao;

import entity.LoginAttempt;
import entity.Test;
import org.hibernate.Session;

import java.util.Optional;
import java.util.UUID;

public class LoginAttemptDao implements BaseDao<LoginAttempt> {

    public Optional<LoginAttempt> findByLogin(Session session, String login) {
        return session.createQuery(
                        "SELECT la FROM LoginAttempt la WHERE la.login = :login", LoginAttempt.class)
                .setParameter("login", login)
                .uniqueResultOptional();
    }

    public void save(Session session, LoginAttempt entity) {
        session.persist(entity);
    }
}
