package servlet;

import entity.TestResult;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestResultServiceImpl;
import util.WebConstants;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@WebServlet(urlPatterns = WebConstants.URL_HISTORY)
public class HistoryServlet extends BaseServlet {
    private TestResultServiceImpl testResultServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        testResultServiceImpl =
                (TestResultServiceImpl) config.getServletContext().getAttribute(WebConstants.RESULT_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            UUID userId = getUser(req).getId();
            List<TestResult> userHistory = testResultServiceImpl.findByUserId(userId);

            req.setAttribute(WebConstants.ATTR_USER_HISTORY, userHistory);
            req.getRequestDispatcher(WebConstants.PATH_HISTORY).forward(req, resp);
        } catch (Exception e) {
            logger.error("Error retrieving history results for user: {}",
                    getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load results");
        }
    }
}
