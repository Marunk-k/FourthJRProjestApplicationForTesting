package dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Test;
import entity.TestQuestion;
import entity.User;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateSessionFactoryUtil;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class TestDao {

    @SneakyThrows
    public List<Test> findAll() {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            Query<Test> query = session.createQuery("FROM Test", Test.class);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }

    }

    public List<Test> findByTopic(String topic) {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT t FROM Test t " +
                    "LEFT JOIN FETCH t.questions q " +
                    "WHERE t.topic = :topic";
            Query<Test> query = session.createQuery(hql, Test.class);
            query.setParameter("topic", topic);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Test findById(UUID testId) {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT t FROM Test t " +
                    "LEFT JOIN FETCH t.createdBy u " +
                    "LEFT JOIN FETCH t.questions q " +
                    "WHERE t.id = :testId";
            Query<Test> query = session.createQuery(hql, Test.class);
            query.setParameter("testId", testId);
            System.out.println("fdfdfdfffdfdfd"+query.getSingleResult().getQuestions());
            return query.getSingleResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @SneakyThrows
    public void save(Test test) {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            for (TestQuestion question : test.getQuestions()) {
                session.persist(question);
            }

            session.persist(test);
            tx.commit();
        }
    }

    @SneakyThrows
    public void deleteTest(Test test) {//UUID testId) {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.remove(test);
            tx.commit();
        }
    }

    @SneakyThrows
    public void update(Test newTest) {
        try (Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.merge(newTest);
            tx.commit();
        }
    }

}
