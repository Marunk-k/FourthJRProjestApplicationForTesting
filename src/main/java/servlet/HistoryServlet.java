package servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.TestResultService;

import java.io.IOException;

@WebServlet(urlPatterns = "/secure/history")
public class HistoryServlet extends HttpServlet {
    private TestResultService testResultService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        testResultService = (TestResultService) config.getServletContext().getAttribute("resultService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        testResultService.prepareHistory(req);
        req.getRequestDispatcher("/secure/history.jsp").forward(req, resp);
    }
}
