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

import java.io.IOException;
import java.util.*;

@WebServlet(urlPatterns = "/secure/testPassing")
public class TestPassingServlet extends HttpServlet {
    private TestServiceImpl testServiceImpl;
    private TestResultServiceImpl testResultServiceImpl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute("testService");
        testResultServiceImpl = (TestResultServiceImpl) config.getServletContext().getAttribute("resultService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            UUID testId = UUID.fromString(req.getParameter("testId"));
            req.setAttribute("test", testServiceImpl.findById(testId).get());
            req.getRequestDispatcher("/secure/testPassing.jsp").forward(req, resp);
        } catch (Exception e)
        {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/secure/tests");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = (User) req.getSession().getAttribute("user");
            if (user == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            UUID testId = UUID.fromString(req.getParameter("testId"));
            Optional<Test> test = testServiceImpl.findById(testId);
            if (test == null) {
                resp.sendRedirect(req.getContextPath() + "/secure/tests");
                return;
            }

            // Собираем ответы пользователя: Map<questionIndex, List<selectedAnswerIndexes>>
            Map<Integer, List<Integer>> userAnswers = new HashMap<>();
            List<TestQuestion> questions = test.get().getQuestions();

            for (int i = 0; i < questions.size(); i++) {
                TestQuestion q = questions.get(i);
                String paramName = "question_" + i + (q.getType() == QuestionType.MULTIPLE ? "[]" : "");
                String[] values = req.getParameterValues(paramName);
                List<Integer> selectedIndexes = values == null ? List.of() :
                        Arrays.stream(values).map(Integer::parseInt).toList();
                userAnswers.put(i, selectedIndexes);
            }

            // Создаём и сохраняем результат теста через сервис
            TestResult testResult = testResultServiceImpl.save(test.get(), user, userAnswers);
            resp.sendRedirect(req.getContextPath() + "/secure/testResult?id=" + testResult.getId());
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/secure/tests");
        }
    }

}