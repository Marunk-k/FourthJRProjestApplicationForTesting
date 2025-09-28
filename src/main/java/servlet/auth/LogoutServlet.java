package servlet.auth;

import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.WebConstants;

import java.io.IOException;

@WebServlet(
        urlPatterns = WebConstants.URL_LOGOUT,
        initParams = {@WebInitParam(name = WebConstants.PARAM_RESOURCE_NAME, value = WebConstants.PATH_LOGIN)}
)
public class LogoutServlet extends AuthServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        authServiceImpl.logout(req, resp);
        resp.sendRedirect(WebConstants.URL_LOGIN);
    }
}
