package service;

import entity.Test;
import entity.TestResult;
import entity.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface TestResultService {
    void save(TestResult result);
    Optional<TestResult> findByTestId(UUID testId);
    List<TestResult> findByUserId(UUID userId);
    List<TestResult> extractBestResults(UUID userId);
    TestResult save(Test test, User user, Map<Integer, List<Integer>> userAnswers);

}
