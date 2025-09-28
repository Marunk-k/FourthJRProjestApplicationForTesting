package service;

import dto.AuthResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

public interface AuthService {
    AuthResult authenticate(HttpServletRequest req);
    boolean register(HttpServletRequest req);
    void logout(HttpServletRequest req, HttpServletResponse resp);
    boolean isAdmin(HttpServletRequest req);
}
