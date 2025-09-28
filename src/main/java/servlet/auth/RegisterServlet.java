package servlet.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.WebConstants;

import java.io.IOException;

@WebServlet(
        urlPatterns = WebConstants.URL_REGISTER,
        initParams = {@WebInitParam(name = WebConstants.PARAM_RESOURCE_NAME, value = WebConstants.PATH_REGISTER)}
)
public class RegisterServlet extends AuthServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            if (authServiceImpl.register(req)) {
                resp.sendRedirect(WebConstants.URL_LOGIN);
            } else {
                req.getSession().setAttribute(WebConstants.ERROR, "Registration error");
                resp.sendRedirect(WebConstants.URL_REGISTER);
            }
        } catch (Exception e) {
            logger.error("Registration error", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Registration error");
        }
    }
}
