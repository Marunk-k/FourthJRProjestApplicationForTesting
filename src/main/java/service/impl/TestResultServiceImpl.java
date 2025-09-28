package service.impl;

import dao.TestResultDao;
import entity.Test;
import entity.TestQuestion;
import entity.TestResult;
import entity.User;
import org.hibernate.SessionFactory;
import service.TestResultService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class TestResultServiceImpl extends BaseServiceImpl implements TestResultService {

    private final TestResultDao testResultDao;

    public TestResultServiceImpl(SessionFactory sessionFactory, TestResultDao testResultDao) {
        super(sessionFactory);
        this.testResultDao = testResultDao;
    }

    public void save(TestResult result) {
        executeWrite(session -> testResultDao.save(session, result));
    }

    public Optional<TestResult> findById(UUID resultId) {
        return executeRead(session -> Optional.ofNullable(
                testResultDao.findById(session, resultId)
        ));
    }

    public List<TestResult> findByUserId(UUID userId) {
        return executeRead(session -> testResultDao.findByUserId(session, userId));
    }

    public List<TestResult> extractBestResults(UUID userId) {
        return executeRead(session -> {
            List<TestResult> results = testResultDao.findBestResultsByUser(session, userId);
            return findBestPerTest(results);
        });
    }

    private ArrayList<TestResult> findBestPerTest(List<TestResult> results) {
        return new ArrayList<>(
                results.stream()
                        .collect(Collectors.toMap(
                                tr -> tr.getTest().getId(),
                                tr -> tr,
                                (existing, replacement) -> existing,
                                LinkedHashMap::new
                        ))
                        .values()
        );
    }

    public TestResult save(Test test, User user, Map<Integer, List<Integer>> userAnswers) {
        return executeWriteWithReturn(session -> {
            TestResult result = createTestResult(test, user, userAnswers);
            testResultDao.save(session, result);
            return result;
        });
    }

    private TestResult createTestResult(Test test, User user, Map<Integer, List<Integer>> userAnswers) {
        int correctCount = countCorrectAnswers(test, userAnswers);
        int questionCount = test.getQuestions().size();
        int score = countScore(correctCount, questionCount);

        return TestResult.builder()
                .test(test)
                .user(user)
                .correctAnswers(correctCount)
                .score(score)
                .completionDate(LocalDateTime.now())
                .totalQuestions(questionCount)
                .build();
    }

    private int countCorrectAnswers(Test test, Map<Integer, List<Integer>> userAnswers) {
        List<TestQuestion> questions = test.getQuestions();
        int correctCount = 0;
        for (int i = 0; i < questions.size(); i++) {
            TestQuestion q = questions.get(i);
            List<Integer> selected = userAnswers.getOrDefault(i, List.of());
            if (selected.equals(q.getRightAnswerIndexes())) {
                correctCount++;
            }
        }
        return correctCount;
    }

    private int countScore(int correctCount, int questionsSize) {
        return (int) ((double) correctCount / questionsSize * 100);
    }
}


