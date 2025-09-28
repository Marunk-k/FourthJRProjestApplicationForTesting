package servlet.auth;

import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import dto.AuthResult;
import util.WebConstants;

import java.io.IOException;

@WebServlet(
        urlPatterns = WebConstants.URL_LOGIN,
        initParams = {@WebInitParam(name = WebConstants.PARAM_RESOURCE_NAME, value = WebConstants.PATH_LOGIN)}
)
public class LoginServlet extends AuthServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        AuthResult result = authServiceImpl.authenticate(req);
        handleAuthenticationResult(result, req, resp);
    }

    private void handleAuthenticationResult(AuthResult result, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        switch (result.getStatus()) {
            case SUCCESS -> handleSuccessfulAuthentication(req, resp);
            case BLOCKED -> handleBlockedAuthentication(resp);
            case FAILED -> handleFailedAuthentication(req, resp);
            default -> handleUnexpectedStatus(resp);
        }
    }

    private void handleSuccessfulAuthentication(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String redirectPath = authServiceImpl.isAdmin(req)
                ? WebConstants.URL_ADMIN_MAIN
                : WebConstants.URL_USER_MAIN;
        resp.sendRedirect(redirectPath);
    }

    private void handleBlockedAuthentication(HttpServletResponse resp) throws IOException {
        resp.sendRedirect(WebConstants.PATH_BLOCKED);
    }

    private void handleFailedAuthentication(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.getSession().setAttribute(WebConstants.ERROR, "Неверный логин или пароль");
        resp.sendRedirect(WebConstants.PATH_LOGIN);
    }

    private void handleUnexpectedStatus(HttpServletResponse resp) throws IOException {
        logger.error("Unexpected authentication status returned by AuthService");
        resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unexpected authentication status");
    }
}
