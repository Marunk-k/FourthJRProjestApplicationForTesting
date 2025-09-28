package dao;

import entity.TestResult;
import org.hibernate.Session;

import java.util.*;

public class TestResultDao implements BaseDao<TestResult>{

    public TestResult findByTestId(Session session, UUID testId) {
        return session.createQuery("SELECT DISTINCT r FROM TestResult r JOIN FETCH r.test WHERE r.test.id = :id", TestResult.class)
                .setParameter("id", testId)
                .uniqueResult();
    }

    public List<TestResult> findByUserId(Session session, UUID userId) {
        return session.createQuery(
                        "SELECT DISTINCT r FROM TestResult r JOIN FETCH r.test WHERE r.user.id = :userId",
                        TestResult.class)
                .setParameter("userId", userId)
                .list();
    }

    public List<TestResult> findBestResultsByUser(Session session, UUID userId) {
        String hql = """
            SELECT tr FROM TestResult tr
            JOIN FETCH tr.test
            WHERE tr.user.id = :userId
            AND tr.score = (
                SELECT MAX(tr2.score)
                FROM TestResult tr2
                WHERE tr2.user.id = :userId
                  AND tr2.test.id = tr.test.id
            )
        """;

        List<TestResult> results = session.createQuery(hql, TestResult.class)
                .setParameter("userId", userId)
                .getResultList();

        Map<UUID, TestResult> bestPerTest = new LinkedHashMap<>();
        for (TestResult tr : results) {
            UUID testId = tr.getTest().getId();
            bestPerTest.putIfAbsent(testId, tr);
        }

        return new ArrayList<>(bestPerTest.values());
    }

    public void save(Session session, TestResult result) {
        session.persist(result);
    }
}
