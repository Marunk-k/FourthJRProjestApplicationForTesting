package servlet.admin;

import entity.Test;
import entity.TestQuestion;
import entity.User;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestServiceImpl;
import servlet.BaseServlet;
import enums.QuestionType;
import util.WebConstants;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = WebConstants.URL_TEST_CREATING)
public class TestCreatingServlet extends BaseServlet {
    private TestServiceImpl testServiceImpl;

    @Override
    public void init(ServletConfig config) {
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute(WebConstants.TEST_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.getRequestDispatcher(WebConstants.PATH_TEST_CREATING).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String testName = req.getParameter(WebConstants.TEST_NAME);
            String topic = req.getParameter(WebConstants.TEST_TOPIC);
            int timeLimitMinutes = extractTimeLimit(req);
            List<TestQuestion> questions = extractQuestionsFromRequest(req);
            User user = getUser(req);

            Test test = Test.builder()
                    .createdBy(user)
                    .name(testName)
                    .topic(topic)
                    .questions(questions)
                    .timeLimitMinutes(timeLimitMinutes)
                    .build();

            questions.forEach(q -> q.setTest(test));
            testServiceImpl.save(test);

            resp.sendRedirect(req.getContextPath() + WebConstants.URL_ADMIN_MAIN);
        } catch (Exception e) {
            logger.error("Error creating test by user: {}", getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to create test");
        }
    }

    private int extractTimeLimit(HttpServletRequest req) {
        String timeLimitParam = req.getParameter(WebConstants.TEST_TIME_LIMIT);
        if (timeLimitParam != null && !timeLimitParam.isEmpty()) {
            return Integer.parseInt(timeLimitParam);
        }
        return 5;
    }

    private List<TestQuestion> extractQuestionsFromRequest(HttpServletRequest req) {
        List<TestQuestion> questions = new ArrayList<>();
        int i = 0;

        while (true) {
            String desc = req.getParameter("questions[" + i + "].description");
            if (desc == null || desc.trim().isEmpty()) {
                break;
            }
            questions.add(createQuestion(req, i));
            i++;
        }
        return questions;
    }

    private TestQuestion createQuestion(HttpServletRequest req, int index) {
        String desc = req.getParameter("questions[" + index + "].description");
        QuestionType type = extractQuestionType(req, index);
        List<String> answers = extractAnswers(req, index);
        List<Integer> rightIndexes = extractCorrectAnswers(req, index, answers.size(), type);

        return TestQuestion.builder()
                .description(desc)
                .answers(answers)
                .rightAnswerIndexes(rightIndexes)
                .type(type)
                .build();
    }

    private QuestionType extractQuestionType(HttpServletRequest req, int index) {
        String typeStr = req.getParameter("questions[" + index + "].type");
        return typeStr != null ? QuestionType.valueOf(typeStr) : QuestionType.SINGLE;
    }

    private List<String> extractAnswers(HttpServletRequest req, int index) {
        List<String> answers = new ArrayList<>();
        int j = 0;
        while (true) {
            String answer = req.getParameter("questions[" + index + "].answers[" + j + "]");
            if (answer == null) {
                break;
            }
            answers.add(answer);
            j++;
        }
        return answers;
    }

    private List<Integer> extractCorrectAnswers(HttpServletRequest req, int index, int answersCount, QuestionType type) {
        List<Integer> rightIndexes = new ArrayList<>();
        String[] corrects = req.getParameterValues("questions[" + index + "].correct");

        if (corrects != null) {
            for (String c : corrects) {
                int idx = Integer.parseInt(c);
                if (idx >= 0 && idx < answersCount) rightIndexes.add(idx);
            }
        }

        if (type == QuestionType.SINGLE && !rightIndexes.isEmpty()) {
            return List.of(rightIndexes.get(0));
        }
        return rightIndexes;
    }
}
