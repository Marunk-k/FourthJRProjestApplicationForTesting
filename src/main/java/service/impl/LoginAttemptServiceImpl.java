package service.impl;

import dao.LoginAttemptDao;
import entity.LoginAttempt;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import service.LoginAttemptService;



import java.util.Optional;

public class LoginAttemptServiceImpl extends BaseServiceImpl implements LoginAttemptService {
    private final LoginAttemptDao loginAttemptDao;

    public LoginAttemptServiceImpl(SessionFactory sessionFactory, LoginAttemptDao loginAttemptDao) {
        super(sessionFactory);
        this.loginAttemptDao = loginAttemptDao;
    }

    public Optional<LoginAttempt> findByLogin(Session session, String login) {
        return loginAttemptDao.findByLogin(session, login);
    }

    public void save(Session session, LoginAttempt attempt) {
        loginAttemptDao.save(session, attempt);
    }

    public void reset(Session session, LoginAttempt attempt) {
        attempt.reset();
        loginAttemptDao.save(session, attempt);
    }

   /* @Override
    public void increment(LoginAttempt attempt) {
        executeWrite(session -> {
            attempt.incrementCountOfAttempts();
            loginAttemptDao.save(session, attempt);
        });
    }*/
}
