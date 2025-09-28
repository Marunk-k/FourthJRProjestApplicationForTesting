package servlet;

import entity.User;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.WebConstants;

public class BaseServlet extends HttpServlet {
    protected static final Logger logger = LoggerFactory.getLogger(BaseServlet.class);

    protected User getUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute(WebConstants.USER);
    }
}