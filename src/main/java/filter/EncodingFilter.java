package filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import util.WebConstants;

import java.io.IOException;

@WebFilter(urlPatterns = WebConstants.URL_ALL)
public class EncodingFilter extends HttpFilter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        req.setCharacterEncoding(WebConstants.UTF);
        res.setCharacterEncoding(WebConstants.UTF);
        res.setContentType(WebConstants.CONTENT_TYPE);
        chain.doFilter(req, res);
    }
}
