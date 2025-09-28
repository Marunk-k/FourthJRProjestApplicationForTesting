package filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import util.WebConstants;

import java.io.IOException;

@WebFilter(urlPatterns = WebConstants.URL_SECURE)
public class AuthenticationFilter extends HttpFilter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpSession session = request.getSession();

        if (session.getAttribute(WebConstants.USER) != null) {
            chain.doFilter(req, res);
        } else {
            req.getRequestDispatcher(WebConstants.PATH_LOGIN).forward(request, res);
        }

    }
}
