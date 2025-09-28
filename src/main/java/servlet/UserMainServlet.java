package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.WebConstants;

import java.io.IOException;

@WebServlet(urlPatterns = WebConstants.URL_USER_MAIN)
public class UserMainServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(WebConstants.PATH_USER_MAIN).forward(req, resp);
    }
}
