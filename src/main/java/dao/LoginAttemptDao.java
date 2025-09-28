package dao;

import entity.LoginAttempt;
import org.hibernate.Session;

import java.util.Optional;
import java.util.UUID;

public class LoginAttemptDao implements BaseDao<LoginAttempt> {

    @Override
    public void save(Session session, LoginAttempt entity) {
        session.persist(entity);
    }

    public Optional<LoginAttempt> findByLogin(Session session, String login) {
        return Optional.ofNullable(session.get(LoginAttempt.class, login));
    }

}
