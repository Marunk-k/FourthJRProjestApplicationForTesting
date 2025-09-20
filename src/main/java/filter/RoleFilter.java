package filter;

import entity.Role;
import entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import service.RoleService;


import java.io.IOException;
import java.util.UUID;

@WebFilter(urlPatterns = "/secure/admin/*")
public class RoleFilter extends HttpFilter {

    private RoleService roleService;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpSession session = ((HttpServletRequest) req).getSession();
        User user = (User) session.getAttribute("user");
        entity.Role role = user.getRole();
        HttpServletRequest request = (HttpServletRequest) req;
        // Role roleAdmin = roleService.findRoleById(UUID.fromString("00000000-0000-0000-0000-000000000001"));

        if (role.getName().equals("ADMIN")) {
            chain.doFilter(req, res);
        } else {
            req.getRequestDispatcher("/secure/userMain").forward(request, res);
        }

    }
}
