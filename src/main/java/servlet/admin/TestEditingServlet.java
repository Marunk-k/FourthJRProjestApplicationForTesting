package servlet.admin;

import entity.Test;
import entity.TestQuestion;
import enums.QuestionType;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestServiceImpl;
import servlet.BaseServlet;
import util.WebConstants;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@WebServlet(urlPatterns = WebConstants.URL_TEST_EDIT)
public class TestEditingServlet extends BaseServlet {
    private TestServiceImpl testServiceImpl;

    @Override
    public void init(ServletConfig config) {
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute(WebConstants.TEST_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            setAttributesForTestEditPage(req);
            req.getRequestDispatcher(WebConstants.PATH_TEST_EDIT).forward(req, resp);
        } catch (Exception e) {
            logger.error("Error loading test edit page for user: {}", getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load edit page");
        }
    }

    private void setAttributesForTestEditPage(HttpServletRequest req) {
        UUID testId = UUID.fromString(req.getParameter("testId"));
        Test test = testServiceImpl.findById(testId).orElseThrow(() -> new NullPointerException("Test not found"));
        req.setAttribute("test", test);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("testId");
        String name = req.getParameter("testName");
        String topic = req.getParameter("testTopic");

        if (idParam == null || name == null || topic == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }

        try {
            UUID testId = UUID.fromString(idParam);
            Optional<Test> otpTest = testServiceImpl.findById(testId);
            if (otpTest.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Test not found");
                return;
            }

            Test test = otpTest.get();
            test.setName(name);
            test.setTopic(topic);

            List<TestQuestion> updatedQuestions = extractQuestionsFromRequest(req);
            updatedQuestions.forEach(q -> q.setTest(test));
            test.setQuestions(updatedQuestions);

            testServiceImpl.update(test);

            resp.sendRedirect(req.getContextPath() + "/secure/admin/testManage");
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid UUID");
        } catch (Exception e) {
            logger.error("Error updating test {} by user {}", idParam, getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to update test");
        }
    }

    private List<TestQuestion> extractQuestionsFromRequest(HttpServletRequest req) {
        List<TestQuestion> questions = new ArrayList<>();
        int i = 0;

        while (true) {
            String desc = req.getParameter("q" + i + "_description");
            if (desc == null || desc.trim().isEmpty()) break;

            String typeStr = req.getParameter("q" + i + "_type");
            QuestionType type = typeStr != null ? QuestionType.valueOf(typeStr) : QuestionType.SINGLE;

            List<String> answers = new ArrayList<>();
            List<Integer> rightIndexes = new ArrayList<>();
            int j = 0;
            while (true) {
                String ans = req.getParameter("q" + i + "_answer" + j);
                if (ans == null) break;
                answers.add(ans);

                String correct = req.getParameter("q" + i + "_correct" + j);
                if (correct != null) {
                    rightIndexes.add(j);
                }
                j++;
            }

            if (type == QuestionType.SINGLE && !rightIndexes.isEmpty()) {
                rightIndexes = List.of(rightIndexes.get(0));
            }

            TestQuestion question = TestQuestion.builder()
                    .description(desc)
                    .type(type)
                    .answers(answers)
                    .rightAnswerIndexes(rightIndexes)
                    .build();

            questions.add(question);
            i++;
        }
        return questions;
    }
}
