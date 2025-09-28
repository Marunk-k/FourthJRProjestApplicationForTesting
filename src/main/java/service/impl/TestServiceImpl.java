package service.impl;

import dao.TestDao;
import entity.Test;
import org.hibernate.SessionFactory;
import service.TestService;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class TestServiceImpl extends BaseServiceImpl implements TestService {

    private final TestDao testDao;

    public TestServiceImpl(SessionFactory sessionFactory ,TestDao testDao) {
        super(sessionFactory);
        this.testDao = testDao;
    }

    public List<Test> getTests(String topicFilter) {
        if (topicFilter != null && !topicFilter.isEmpty()) {
            return executeRead(session -> testDao.findByTopic(session, topicFilter));
        }
        return executeRead(testDao::findAll);
    }

    public Set<String> getAllTopics() {
        return executeRead(testDao::findAllTopics);
    }

    public void save(Test test) {
        executeWrite(session -> {
            test.getQuestions().forEach(q -> q.setTest(test));
            testDao.save(session, test);
        });
    }

    public void update(Test test) {
        executeWrite(session -> {
            test.getQuestions().forEach(q -> q.setTest(test));
            testDao.update(session, test);
        });
    }

    public void delete(UUID testId) {
        executeWrite(session -> {
            Test test = testDao.findById(session, testId);
            if (test != null) {
                testDao.delete(session, test);
            }
        });
    }

    public Optional<Test> findById(UUID testId) {
        return executeRead(session -> Optional.ofNullable(
                testDao.findById(session, testId)
        ));
    }
}
