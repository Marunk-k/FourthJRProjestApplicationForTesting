package servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servlet.BaseServlet;
import util.WebConstants;

import java.io.IOException;

@WebServlet(urlPatterns = WebConstants.URL_ADMIN_MAIN)
public class AdminMainServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.getRequestDispatcher(WebConstants.PATH_ADMIN_MAIN).forward(req, resp);
        } catch (Exception e) {
            logger.error("Error loading admin main page for user: {}", getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load admin main page");
        }
    }
}
