package servlet.Test;

import entity.TestResult;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestResultServiceImpl;
import util.WebConstants;

import java.io.IOException;
import java.util.UUID;

@WebServlet(WebConstants.URL_TEST_RESULT)
public class TestResultServlet extends HttpServlet {
    TestResultServiceImpl testResultServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        testResultServiceImpl = (TestResultServiceImpl) config.getServletContext().getAttribute(WebConstants.RESULT_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UUID resultId = UUID.fromString(req.getParameter(WebConstants.ID));
        TestResult testResult = testResultServiceImpl.findById(resultId).orElseThrow(() -> new IllegalArgumentException("Результат теста с id=" + resultId + " не найден"));
        req.setAttribute(WebConstants.TEST_RESULT, testResult);

        req.getRequestDispatcher(WebConstants.PATH_TEST_RESULT).forward(req, resp);
    }


}