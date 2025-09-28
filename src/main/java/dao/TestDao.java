package dao;

import entity.Test;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.hibernate.Session;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RequiredArgsConstructor
public class TestDao implements BaseDao<Test>{

    public List<Test> findAll(Session session) {
        return session.createQuery("SELECT DISTINCT t FROM Test t ", Test.class)
                .list();
    }

    public Test findById(Session session, UUID testId) {
        Test test = session.get(Test.class, testId);
        Hibernate.initialize(test.getQuestions());

        return test;
    }

    public Set<String> findAllTopics(Session session) {
        return new HashSet<>(session.createQuery("SELECT DISTINCT t.topic FROM Test t", String.class)
                .list());
    }

    public List<Test> findByTopic(Session session, String topic) {
        return session.createQuery("SELECT DISTINCT t FROM Test t WHERE t.topic = :topic", Test.class)
                .setParameter("topic", topic)
                .list();
    }

    public void save(Session session, Test test) {
        session.persist(test);
    }

    public void delete(Session session, Test test) {
        session.remove(test);
    }

    public void update(Session session, Test test) {
        session.merge(test);
    }
}
