package servlet;

import entity.TestResult;
import entity.User;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestResultServiceImpl;
import util.WebConstants;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = WebConstants.URL_MY_RESULTS)
public class MyResultsServlet extends BaseServlet {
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
            User user = getUser(req);
            List<TestResult> bestResults = testResultServiceImpl.extractBestResults(user.getId());

            req.setAttribute(WebConstants.ATTR_BEST_RESULTS, bestResults);
            req.getRequestDispatcher(WebConstants.PATH_MY_RESULTS).forward(req, resp);
        } catch (Exception e) {
            logger.error("Error retrieving best results for user: {}",
                    getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load results");
        }
    }
}
