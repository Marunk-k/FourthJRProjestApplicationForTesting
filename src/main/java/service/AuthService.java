package service;

import dto.Credentials;
import dto.LoginAttempt;
import entity.Role;
import entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import util.AuthResult;
import util.CredentialsExtractor;
import util.Status;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
public class AuthService {

    private final Map<String, LoginAttempt> loginAttempts = new ConcurrentHashMap<>();
    private final CredentialsExtractor credentialsExtractor;
    private final UserService userService;
    private RoleService roleService;

    public AuthResult authenticate(HttpServletRequest req) {
        Credentials credentials = credentialsExtractor.extract(req);

        loginAttempts.putIfAbsent(credentials.getLogin(), new LoginAttempt());
        LoginAttempt loginAttempt = loginAttempts.get(credentials.getLogin());

        if (loginAttempt.isBlocked()) {
            return new AuthResult(Status.BLOCKED);
        }

        if (loginAttempt.isBlockedExpired()) {
            loginAttempt.reset();
        }

        Optional<User> optionalUser = userService.findUserByCredentials(credentials);

        if (optionalUser.isPresent()) {
            loginAttempt.reset();
            setUserInSession(optionalUser.get(), req);
            return new AuthResult(Status.SUCCESS);
        } else {
            loginAttempt.incrementCountOfAttempts();
            return new AuthResult(Status.FAILED);
        }
    }

    private void setUserInSession(User user, HttpServletRequest req) {
        req.getSession().setAttribute("user", user);
    }

    public boolean register(HttpServletRequest req) throws IOException {
        Credentials credentials = credentialsExtractor.extract(req);
        String hashedPassword = BCrypt.hashpw(credentials.getPassword(), BCrypt.gensalt());
        credentials.setPassword(hashedPassword);
        if (userService.isExist(credentials.getLogin())) {
            return false;
        } else {
            userService.save(credentials);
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
        entity.Role role = user.getRole();
       // Role roleAdmin = roleService.findRoleById(UUID.fromString("00000000-0000-0000-0000-000000000001"));

        return role.getName().equals("ADMIN");
    }
}
