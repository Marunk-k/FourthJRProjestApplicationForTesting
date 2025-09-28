package dao;

import entity.TestResult;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

public class TestResultDao implements BaseDao<TestResult>{

    public TestResult findById(Session session, UUID resultId) {
        return session.createQuery("SELECT DISTINCT r FROM TestResult r JOIN FETCH r.test WHERE r.id = :id", TestResult.class)
                .setParameter("id", resultId)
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

        Map<UUID, TestResult> bestPerTest = findBestPerTest(results);

        return new ArrayList<>(bestPerTest.values());
    }

    private Map<UUID, TestResult> findBestPerTest(List<TestResult> results) {
        return results.stream()
                .collect(Collectors.toMap(
                        tr -> tr.getTest().getId(),
                        tr -> tr,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    public void save(Session session, TestResult result) {
        session.persist(result);
    }
}
