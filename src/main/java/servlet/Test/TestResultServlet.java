package servlet.Test;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.TestResultService;

import java.io.IOException;

@WebServlet("/secure/testResult")
public class TestResultServlet extends HttpServlet {
    TestResultService testResultService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        testResultService = (TestResultService) config.getServletContext().getAttribute("resultService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (testResultService.prepareResult2(req)) {
            req.getRequestDispatcher("/secure/testResult.jsp").forward(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/secure/tests");
        }
        req.getRequestDispatcher("/secure/testResult.jsp").forward(req, resp);
    }
}