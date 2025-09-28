package servlet.Test;

import entity.Test;
import entity.TestQuestion;
import entity.TestResult;
import entity.User;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestResultServiceImpl;
import service.impl.TestServiceImpl;
import enums.QuestionType;
import util.WebConstants;

import java.io.IOException;
import java.util.*;

@WebServlet(urlPatterns = WebConstants.URL_TEST_PASSING)
public class TestPassingServlet extends HttpServlet {
    private TestServiceImpl testServiceImpl;
    private TestResultServiceImpl testResultServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute(WebConstants.TEST_SERVICE);
        testResultServiceImpl = (TestResultServiceImpl) config.getServletContext().getAttribute(WebConstants.RESULT_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            UUID testId = UUID.fromString(req.getParameter(WebConstants.TEST_ID));
            Test test = testServiceImpl.findById(testId).orElseThrow(() -> new NullPointerException("Test not found"));
            req.setAttribute(WebConstants.TEST, test);

            req.getRequestDispatcher(WebConstants.PATH_TEST_PASSING).forward(req, resp);
        } catch (Exception e)
        {
            resp.sendRedirect(req.getContextPath() + WebConstants.PATH_TESTS_NON_JSP);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = (User) req.getSession().getAttribute(WebConstants.USER);
            if (user == null) {
                resp.sendRedirect(req.getContextPath() + WebConstants.URL_LOGIN);
                return;
            }

            UUID testId = UUID.fromString(req.getParameter(WebConstants.TEST_ID));
            Test test = testServiceImpl.findById(testId)
                    .orElseThrow(() -> new RuntimeException("Test not found"));

            Map<Integer, List<Integer>> userAnswers = new HashMap<>();
            List<TestQuestion> questions = test.getQuestions();

            for (int i = 0; i < questions.size(); i++) {
                TestQuestion q = questions.get(i);
                String paramName = "question_" + i + (q.getType() == QuestionType.MULTIPLE ? "[]" : "");
                String[] values = req.getParameterValues(paramName);
                List<Integer> selectedIndexes = values == null ? List.of() :
                        Arrays.stream(values).map(Integer::parseInt).toList();
                userAnswers.put(i, selectedIndexes);
            }

            TestResult testResult = testResultServiceImpl.save(test, user, userAnswers);
            resp.sendRedirect(req.getContextPath() + WebConstants.PATH_TEST_RESULT_NON_JSP_WITH_ID + testResult.getId());
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + WebConstants.PATH_TESTS_NON_JSP);
        }
    }

}