package servlet.admin;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestServiceImpl;
import servlet.BaseServlet;
import util.WebConstants;

import java.io.IOException;
import java.util.UUID;

@WebServlet(urlPatterns = WebConstants.URL_TEST_MANAGE)
public class TestManageServlet extends BaseServlet {
    private TestServiceImpl testServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute(WebConstants.TEST_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            setAttributesForTestManagePage(req);
            req.getRequestDispatcher(WebConstants.PATH_TEST_MANAGE).forward(req, resp);
        } catch (Exception e) {
            logger.error("Error loading test manage page for user: {}", getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load test management page");
        }
    }

    private void setAttributesForTestManagePage(HttpServletRequest req) {
        String topicFilter = req.getParameter(WebConstants.TOPIC_FILTER);
        req.setAttribute(WebConstants.CURRENT_FILTER, topicFilter);
        req.setAttribute(WebConstants.TESTS, testServiceImpl.getTests(topicFilter));
        req.setAttribute(WebConstants.UNIQUE_TOPICS, testServiceImpl.getAllTopics());
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String testId = req.getParameter(WebConstants.TEST_ID);
            if (testId != null) {
                testServiceImpl.delete(UUID.fromString(testId));
            }
            resp.sendRedirect(req.getContextPath() + WebConstants.PATH_TEST_MANAGE_NON_JSP);
        } catch (Exception e) {
            logger.error("Error deleting test for user: {}", getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to delete test");
        }
    }
}
