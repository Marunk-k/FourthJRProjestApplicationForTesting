package servlet.Test;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestServiceImpl;

import java.io.IOException;

@WebServlet(urlPatterns = "/secure/tests")
public class AllTestsServlet extends HttpServlet {
    private TestServiceImpl testServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute("testService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setAttributesForTestsPage(req);
        req.getRequestDispatcher("/secure/tests.jsp").forward(req, resp);
    }

    private void setAttributesForTestsPage(HttpServletRequest req) {
        String topicFilter = req.getParameter("topicFilter");
        req.setAttribute("currentFilter", topicFilter);
        req.setAttribute("tests", testServiceImpl.getTests(topicFilter));
        req.setAttribute("uniqueTopics", testServiceImpl.getAllTopics());
    }
}
