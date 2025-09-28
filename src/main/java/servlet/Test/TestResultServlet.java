package servlet.Test;

import entity.TestResult;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestResultServiceImpl;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/secure/testResult")
public class TestResultServlet extends HttpServlet {
    TestResultServiceImpl testResultServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        testResultServiceImpl = (TestResultServiceImpl) config.getServletContext().getAttribute("resultService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UUID resultId = UUID.fromString(req.getParameter("id"));
        TestResult testResult = testResultServiceImpl.findById(resultId).orElseThrow(() -> new IllegalArgumentException("Результат теста с id=" + resultId + " не найден"));
        req.setAttribute("testResult", testResult);

        req.getRequestDispatcher("/secure/testResult.jsp").forward(req, resp);
    }


}