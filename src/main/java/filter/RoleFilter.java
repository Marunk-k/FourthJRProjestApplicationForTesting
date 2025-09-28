package filter;

import entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import enums.Role;
import util.WebConstants;

import java.io.IOException;

@WebFilter(urlPatterns = WebConstants.URL_ADMIN)
public class RoleFilter extends HttpFilter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute(WebConstants.USER);
        Role role = user.getRole();


        if (role.equals(Role.ADMIN)) {
            chain.doFilter(req, res);
        } else {
            req.getRequestDispatcher(WebConstants.PATH_USER_MAIN_NON_JSP).forward(request, res);
        }

    }
}
