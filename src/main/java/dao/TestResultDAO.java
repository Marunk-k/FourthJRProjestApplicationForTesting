package dao;

import entity.Test;
import entity.TestResult;
import entity.User;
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
            String hql = "SELECT DISTINCT tr FROM TestResult tr " +
                    "LEFT JOIN FETCH tr.test t " +
                    "LEFT JOIN FETCH tr.user u " +
                    "WHERE tr.user.id = :userId";
            Query<TestResult> query = session.createQuery(hql, TestResult.class);
            query.setParameter("userId", userId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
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
