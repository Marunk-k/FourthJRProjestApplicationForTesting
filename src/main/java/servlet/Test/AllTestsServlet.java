package servlet.Test;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestServiceImpl;
import util.WebConstants;

import java.io.IOException;

@WebServlet(urlPatterns = WebConstants.URL_TESTS)
public class AllTestsServlet extends HttpServlet {
    private TestServiceImpl testServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute(WebConstants.TEST_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setAttributesForTestsPage(req);
        req.getRequestDispatcher(WebConstants.PATH_TESTS).forward(req, resp);
    }

    private void setAttributesForTestsPage(HttpServletRequest req) {
        String topicFilter = req.getParameter(WebConstants.TOPIC_FILTER);
        req.setAttribute(WebConstants.CURRENT_FILTER, topicFilter);
        req.setAttribute(WebConstants.TESTS, testServiceImpl.getTests(topicFilter));
        req.setAttribute(WebConstants.UNIQUE_TOPICS, testServiceImpl.getAllTopics());
    }
}
