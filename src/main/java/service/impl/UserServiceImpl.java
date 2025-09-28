package service.impl;

import dao.UserDao;
import dto.Credentials;
import entity.User;
import org.hibernate.SessionFactory;
import org.mindrot.jbcrypt.BCrypt;
import enums.Role;
import service.UserService;

import java.util.Optional;

public class UserServiceImpl extends BaseServiceImpl implements UserService {

    private final UserDao userDao;

    public UserServiceImpl(SessionFactory sessionFactory ,UserDao userDao) {
        super(sessionFactory);
        this.userDao = userDao;
    }

    @Override
    public User findUserByLogin(String login) {
        return executeRead(session -> userDao.findByLogin(session, login));
    }

    public void save(Credentials credentials) {
        executeWrite(session -> {
            User user = User.builder()
                    .role(Role.USER)
                    .login(credentials.getLogin())
                    .password(credentials.getPassword())
                    .build();
            userDao.save(session, user);
        });
    }

    public Optional<User> findUserByCredentials(Credentials credentials) {
        return executeRead(session -> {
            User user = userDao.findByLogin(session, credentials.getLogin());
            if (user != null && isPasswordValid(credentials.getPassword(),user)) {
                return Optional.of(user);
            }
            return Optional.empty();
        });
    }

    private boolean isPasswordValid(String password, User userOpt) {
        String storedHash = userOpt.getPassword();
        return BCrypt.checkpw(password, storedHash);
    }

    public boolean isExist(String login) {
        return executeRead(session -> {
            User user = userDao.findByLogin(session, login);
            return user != null;
        });
    }
}
