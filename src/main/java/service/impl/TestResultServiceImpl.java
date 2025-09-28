package service.impl;

import dao.TestResultDao;
import entity.Test;
import entity.TestQuestion;
import entity.TestResult;
import entity.User;
import org.hibernate.SessionFactory;
import service.TestResultService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class TestResultServiceImpl extends BaseServiceImpl implements TestResultService {

    private final TestResultDao testResultDao;

    public TestResultServiceImpl(SessionFactory sessionFactory, TestResultDao testResultDao) {
        super(sessionFactory);
        this.testResultDao = testResultDao;
    }

    public void save(TestResult result) {
        executeWrite(session -> testResultDao.save(session, result));
    }

    public Optional<TestResult> findByTestId(UUID testId) {
        return executeRead(session -> Optional.ofNullable(
                testResultDao.findByTestId(session, testId)
        ));
    }

    public List<TestResult> findByUserId(UUID userId) {
        return executeRead(session -> testResultDao.findByUserId(session, userId));
    }

    public List<TestResult> extractBestResults(UUID userId) {
        return executeRead(session -> testResultDao.findBestResultsByUser(session, userId));
    }

    public TestResult save(Test test, User user, Map<Integer, List<Integer>> userAnswers) {
        TestResult result = createTestResult(test, user, userAnswers);
        executeWrite(session -> testResultDao.save(session, result));
        return result;
    }

    private TestResult createTestResult(Test test, User user, Map<Integer, List<Integer>> userAnswers) {
        TestResult result = TestResult.builder()
                .test(test)
                .user(user)
                .completionDate(LocalDateTime.now())
                .totalQuestions(test.getQuestions().size())
                .build();

        int correctCount = 0;
        List<TestQuestion> questions = test.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            TestQuestion q = questions.get(i);
            List<Integer> selected = userAnswers.getOrDefault(i, List.of());
            if (selected.equals(q.getRightAnswerIndexes())) {
                correctCount++;
            }
        }

        result.setCorrectAnswers(correctCount);
        result.setScore((int) ((double) correctCount / questions.size() * 100));
        return result;
    }
}


