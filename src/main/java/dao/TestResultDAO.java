package dao;

import entity.Test;
import entity.TestResult;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateSessionFactoryUtil;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class TestResultDAO {

    public List<TestResult> findAllByUserId(UUID userId) {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            Query<TestResult> query = session.createQuery("FROM TestResult", TestResult.class);
            return query.list(); // тут пока все а не по юзеру
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }

    }

    @SneakyThrows
    public void save(TestResult testResult) {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(testResult);
            tx.commit();
        }
    }
}
