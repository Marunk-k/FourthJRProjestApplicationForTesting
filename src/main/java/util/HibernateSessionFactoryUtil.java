package util;

import entity.Test;
import entity.TestQuestion;
import entity.User;
import lombok.Getter;
import org.hibernate.Hibernate;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

import java.util.Properties;

public class HibernateSessionFactoryUtil {
    private static SessionFactory sessionFactory;

    private HibernateSessionFactoryUtil() {}

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Properties properties = new Properties();

                properties.put(Environment.DRIVER, WebConstants.HIBERNATE_DRIVER);
                properties.put(Environment.URL, WebConstants.HIBERNATE_URL);
                properties.put(Environment.USER, WebConstants.HIBERNATE_USER);
                properties.put(Environment.PASS, WebConstants.HIBERNATE_PASS);
                properties.put(Environment.DIALECT, WebConstants.HIBERNATE_DIALECT);

                properties.put(Environment.C3P0_MIN_SIZE, WebConstants.C3P0_MIN_SIZE);
                properties.put(Environment.C3P0_MAX_SIZE, WebConstants.C3P0_MAX_SIZE);
                properties.put(Environment.C3P0_TIMEOUT, WebConstants.C3P0_TIMEOUT);
                properties.put(Environment.C3P0_MAX_STATEMENTS, WebConstants.C3P0_MAX_STATEMENTS);

                properties.put(Environment.SHOW_SQL, WebConstants.HIBERNATE_SHOW_SQL);
                properties.put(Environment.FORMAT_SQL, WebConstants.HIBERNATE_FORMAT_SQL);
                properties.put(Environment.HBM2DDL_AUTO, WebConstants.HIBERNATE_HBM2DDL_AUTO);

                StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                        .applySettings(properties)
                        .build();

                Metadata metadata = new MetadataSources(standardRegistry)
                        .addAnnotatedClass(entity.User.class)
                        .addAnnotatedClass(entity.Test.class)
                        .addAnnotatedClass(entity.TestQuestion.class)
                        .addAnnotatedClass(entity.TestResult.class)
                        .addAnnotatedClass(entity.LoginAttempt.class)
                        .getMetadataBuilder()
                        .build();

                sessionFactory = metadata.getSessionFactoryBuilder().build();
            } catch (Exception e) {
                System.err.println("Initial SessionFactory creation failed: " + e);
                throw new ExceptionInInitializerError(e);
            }
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}