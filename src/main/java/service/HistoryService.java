package service;

import dao.HistoryDao;
import entity.History;
import entity.TestResult;
import entity.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class HistoryService {
    private final HistoryDao historyDao;
    private final TestService testService;

    public List<History> findByUserId(UUID id) {
        return historyDao.findByUserId(id);
    }

    public List<TestResult> extractBestResults(UUID id) {
        List<History> history = findByUserId(id);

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
                .toList();
    }

    public void saveResult(TestResult result, HttpServletRequest req) {
        User user = ((User)req.getSession().getAttribute("user"));

        History history = History.builder()
                .id(UUID.randomUUID())
                .user(user)
                .testResult(result)
                .completionDate(LocalDateTime.now())
                .build();

        historyDao.save(history);
    }

    public void prepareResult(HttpServletRequest req) {
        TestResult result = testService.extractResult(req);
        saveResult(result, req);
        req.getSession().setAttribute("testResult", result);
    }

    public void prepareHistory(HttpServletRequest req) {
        UUID userId = ((User)req.getSession().getAttribute("user")).getId();
        List<History> userHistory = findByUserId(userId);
        req.setAttribute("userHistory", userHistory);
    }

    public void prepareBestResults(HttpServletRequest req) {
        UUID userId = ((User)req.getSession().getAttribute("user")).getId();
        List<TestResult> bestResults = extractBestResults(userId);
        req.setAttribute("bestResults", bestResults);
    }
}
