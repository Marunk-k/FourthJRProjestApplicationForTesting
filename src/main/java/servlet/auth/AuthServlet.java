package servlet.auth;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.AuthServiceImpl;
import service.impl.UserServiceImpl;
import util.CredentialsExtractor;
import util.WebConstants;
import servlet.BaseServlet;

import java.io.IOException;

@WebServlet(urlPatterns = WebConstants.URL_AUTH)
public class AuthServlet extends BaseServlet {

    protected UserServiceImpl userServiceImpl;
    protected CredentialsExtractor credentialsExtractor;
    protected AuthServiceImpl authServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        userServiceImpl = (UserServiceImpl) config.getServletContext().getAttribute(WebConstants.USER_SERVICE);
        credentialsExtractor = (CredentialsExtractor) config.getServletContext().getAttribute(WebConstants.CREDENTIALS_EXTRACTOR);
        authServiceImpl = (AuthServiceImpl) config.getServletContext().getAttribute(WebConstants.AUTH_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(getInitParameter(WebConstants.PARAM_RESOURCE_NAME)).forward(req, resp);
    }


}
