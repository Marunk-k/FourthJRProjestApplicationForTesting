package service;

import dao.TestDao;
import dao.TestResultDAO;
import dao.UserDao;
import entity.Test;
import entity.TestQuestion;
import entity.TestResult;
import entity.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import util.QuestionType;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TestResultService {
    private final TestResultDAO testResultDAO;
    private final TestDao testDao;
    private final UserDao userDao;

    public boolean prepareResult(HttpServletRequest req) {
        TestResult result = extractResult(req);
        if (result == null) {
            return false;
        }
        testResultDAO.save(result);
        req.getSession().setAttribute("testResult", result);
        return true;
    }


    public TestResult extractResult(HttpServletRequest req) {
        UUID testId = UUID.fromString(req.getParameter("testId"));
        Test test = testDao.findById(testId);
        Map<Integer, List<Integer>> userAnswers = extractUserAnswers(req, test);
        User user = ((User)req.getSession().getAttribute("user"));
        return evaluateTest(test, userAnswers, user);
    }


    private Map<Integer, List<Integer>> extractUserAnswers(HttpServletRequest req, Test test) {
        Map<Integer, List<Integer>> userAnswers = new HashMap<>();

        for (int i = 0; i < test.getQuestions().size(); i++) {
            TestQuestion question = test.getQuestions().get(i);
            List<Integer> answerIndexes = extractAnswerForQuestion(req, i, question);

            if (!answerIndexes.isEmpty()) {
                userAnswers.put(i, answerIndexes);
            }
        }

        return userAnswers;
    }

    private List<Integer> extractAnswerForQuestion(HttpServletRequest req, int questionIndex, TestQuestion question) {
        String paramName = "question_" + questionIndex;
        String[] values;

        if (question.getType() == QuestionType.MULTIPLE) {
            values = req.getParameterValues(paramName + "[]");
        } else {
            String singleVal = req.getParameter(paramName);
            values = singleVal != null ? new String[]{singleVal} : null;
        }

        if (values == null) {
            return Collections.emptyList();
        }

        return Arrays.stream(values)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    private TestResult evaluateTest(Test test, Map<Integer, List<Integer>> userAnswers, User user) {
        int totalQuestions = test.getQuestions().size();
        int correctAnswers = 0;

        for (int i = 0; i < totalQuestions; i++) {
            TestQuestion question = test.getQuestions().get(i);
            List<Integer> correctIndexes = question.getRightAnswerIndexes();
            List<Integer> givenIndexes = userAnswers.getOrDefault(i, Collections.emptyList());

            if (isAnswerCorrect(question, correctIndexes, givenIndexes)) {
                correctAnswers++;
            }
        }

        return buildTestResult(test, totalQuestions, correctAnswers, user);
    }

    private TestResult buildTestResult(Test test, int totalQuestions, int correctAnswers, User user) {
        int score = calculateScore(totalQuestions, correctAnswers);
        // тут пробелма

        return TestResult.builder()
                .test(test)
                .user(user)
                .completionDate(LocalDateTime.now())
                .totalQuestions(totalQuestions)
                .correctAnswers(correctAnswers)
                .score(score)
                .build();

        /*return TestResult.builder()
                .test(test)
                .testName(test.getName())
                .testTopic(test.getTopic())
                .totalQuestions(totalQuestions)
                .correctAnswers(correctAnswers)
                .score(score)
                .build();*/
    }

    private int calculateScore(int totalQuestions, int correctAnswers) {
        return (int) Math.round((double) correctAnswers / totalQuestions * 100);
    }

    private boolean isAnswerCorrect(TestQuestion question,
                                    List<Integer> correctIndexes,
                                    List<Integer> givenIndexes) {
        if (question.getType() == QuestionType.SINGLE) {
            return givenIndexes.size() == 1 && correctIndexes.contains(givenIndexes.get(0));
        } else {
            return new HashSet<>(givenIndexes).equals(new HashSet<>(correctIndexes));
        }
    }







    public void prepareHistory(HttpServletRequest req) {
        UUID userId = ((User)req.getSession().getAttribute("user")).getId();
        List<TestResult> testResults = testResultDAO.findAllByUserId(userId);
        req.setAttribute("userHistory", testResults);
    }

    public void prepareBestResults(HttpServletRequest req) {
       /* UUID userId = ((User)req.getSession().getAttribute("user")).getId();
        List<TestResult> bestResults = extractBestResults(userId);
        req.setAttribute("bestResults", bestResults);*/
    }

   // public List<TestResult> extractBestResults(UUID id) {
        /*List<History> history = findByUserId(id);

        return history.stream()
                .map(History::getTestResult)
                .filter(tr -> tr.getTest() != null) // Фильтруем результаты с существующими тестами
                .collect(Collectors.toMap(
                        testResult -> testResult.getTest().getId(), // Используем ID теста из связи
                        testResult -> testResult,
                        (existing, replacement) ->
                                existing.getScore() >= replacement.getScore() ? existing : replacement
                ))
                .values()
                .stream()
                .toList();*/
    //}


    /*

    public void prepareResult(HttpServletRequest req) {
        TestResult result = testService.extractResult(req);
        saveResult(result, req);
        req.getSession().setAttribute("testResult", result);
    }*/

    private void setAttribute(HttpServletRequest req, TestResult result) {
        req.getSession().removeAttribute("testResult");
        req.setAttribute("testResult", result);
    }
}
