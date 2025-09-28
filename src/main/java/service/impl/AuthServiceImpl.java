package service.impl;

import dto.Credentials;
import entity.LoginAttempt;
import entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.mindrot.jbcrypt.BCrypt;
import dto.AuthResult;
import service.AuthService;
import service.LoginAttemptService;
import util.CredentialsExtractor;
import enums.Role;
import enums.Status;

import java.util.Optional;


public class AuthServiceImpl extends BaseServiceImpl implements AuthService {

    private final CredentialsExtractor credentialsExtractor;
    private final UserServiceImpl userServiceImpl;
    private final LoginAttemptService loginAttemptService;

    public AuthServiceImpl(SessionFactory sessionFactory, CredentialsExtractor credentialsExtractor, UserServiceImpl userServiceImpl, LoginAttemptService loginAttemptService) {
        super(sessionFactory);
        this.credentialsExtractor = credentialsExtractor;
        this.userServiceImpl = userServiceImpl;
        this.loginAttemptService = loginAttemptService;
    }

    public AuthResult authenticate(HttpServletRequest req) {

        Credentials credentials = credentialsExtractor.extract(req);

        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            String login = credentials.getLogin();
            Optional<LoginAttempt> optionalAttempt = loginAttemptService.findByLogin(session, login);

            optionalAttempt.ifPresent(attempt -> {
                if (attempt.isBlockedExpired()) {
                    attempt.reset();
                    loginAttemptService.save(session, attempt);
                }
            });

            if (optionalAttempt.isPresent() && optionalAttempt.get().isBlocked()) {
                return new AuthResult(Status.BLOCKED);
            }

            Optional<User> optionalUser = userServiceImpl.findUserByCredentials(credentials);
            AuthResult result;

            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                // Только если пользователь не заблокирован, сбрасываем попытки
                optionalAttempt.ifPresent(attempt -> loginAttemptService.reset(session, attempt));
                setUserInSession(user, req);
                result = new AuthResult(Status.SUCCESS);

            } else {
                LoginAttempt attempt = optionalAttempt.orElse(LoginAttempt.builder()
                        .login(login)
                        .countAttempts(0)
                        .build());

                if (attempt.isBlockedExpired()) {
                    attempt.reset();
                }

                attempt.incrementCountOfAttempts();
                loginAttemptService.save(session, attempt);

                result = new AuthResult(Status.FAILED);
            }

            session.getTransaction().commit();
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private void setUserInSession(User user, HttpServletRequest req) {
        req.getSession().setAttribute("user", user);
    }

    public boolean register(HttpServletRequest req) {
        Credentials credentials = credentialsExtractor.extract(req);
        String hashedPassword = BCrypt.hashpw(credentials.getPassword(), BCrypt.gensalt());
        credentials.setPassword(hashedPassword);
        if (userServiceImpl.isExist(credentials.getLogin())) {
            return false;
        } else {
            userServiceImpl.save(credentials);
            return true;
        }
    }

    public void logout(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        Role role = user.getRole();
        return role.equals(Role.ADMIN);
    }
}
