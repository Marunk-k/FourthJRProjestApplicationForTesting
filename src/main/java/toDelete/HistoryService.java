/*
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



}
*/
