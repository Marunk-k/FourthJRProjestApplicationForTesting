package service.impl;

import dao.LoginAttemptDao;
import entity.LoginAttempt;
import org.hibernate.SessionFactory;
import service.LoginAttemptService;



import java.util.Optional;

public class LoginAttemptServiceImpl extends BaseServiceImpl implements LoginAttemptService {
    private final LoginAttemptDao loginAttemptDao;

    public LoginAttemptServiceImpl(SessionFactory sessionFactory, LoginAttemptDao loginAttemptDao) {
        super(sessionFactory);
        this.loginAttemptDao = loginAttemptDao;
    }

    @Override
    public Optional<LoginAttempt> findByLogin(String login) {
        return executeRead(session -> loginAttemptDao.findByLogin(session, login));
    }

    @Override
    public void save(LoginAttempt attempt) {
        executeWrite(session -> loginAttemptDao.save(session, attempt));
    }

    @Override
    public void reset(LoginAttempt attempt) {
        executeWrite(session -> {
            attempt.reset();
            loginAttemptDao.save(session, attempt);
        });
    }

    @Override
    public void increment(LoginAttempt attempt) {
        executeWrite(session -> {
            attempt.incrementCountOfAttempts();
            loginAttemptDao.save(session, attempt);
        });
    }
}
