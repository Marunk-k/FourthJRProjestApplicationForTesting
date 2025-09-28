package service;

import entity.LoginAttempt;
import org.hibernate.Session;

import java.util.Optional;

public interface LoginAttemptService {
    Optional<LoginAttempt> findByLogin(Session session, String login);
    void save(Session session, LoginAttempt attempt);
    void reset(Session session, LoginAttempt attempt);
}
