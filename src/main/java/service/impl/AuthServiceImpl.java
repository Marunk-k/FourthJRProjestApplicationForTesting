package service.impl;

import dto.Credentials;
import entity.LoginAttempt;
import entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import dto.AuthResult;
import service.AuthService;
import service.LoginAttemptService;
import util.CredentialsExtractor;
import enums.Role;
import enums.Status;

import java.util.Optional;

@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final CredentialsExtractor credentialsExtractor;
    private final UserServiceImpl userServiceImpl;
    private final LoginAttemptService loginAttemptService;

    public AuthResult authenticate(HttpServletRequest req) {
        Credentials credentials = credentialsExtractor.extract(req);
        Optional<User> optionalUser = userServiceImpl.findUserByCredentials(credentials);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            loginAttemptService.findByLogin(credentials.getLogin()).ifPresent(loginAttemptService::reset);
            setUserInSession(user, req);
            return new AuthResult(Status.SUCCESS);
        } else {
            String login = credentials.getLogin();
            LoginAttempt attempt = loginAttemptService.findByLogin(login)
                    .orElse(LoginAttempt.builder()
                            .login(login)
                            .countAttempts(0)
                            .build());

            if (attempt.isBlocked()) {
                return new AuthResult(Status.BLOCKED);
            }

            if (attempt.isBlockedExpired()) {
                attempt.reset();
            }

            attempt.incrementCountOfAttempts();
            loginAttemptService.save(attempt);

            return new AuthResult(Status.FAILED);
        }


        /*loginAttemptService.findByUserId(user.getId()).ifPresent(loginAttemptService::reset);
        setUserInSession(user, req);
        return new AuthResult(Status.SUCCESS);*/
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
