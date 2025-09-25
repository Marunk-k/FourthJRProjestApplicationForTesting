package util;

import entity.Test;
import entity.TestQuestion;
import entity.User;
import lombok.Getter;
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
        try {
            Properties properties = new Properties();

            // Базовая конфигурация
            properties.put(Environment.DRIVER, "org.postgresql.Driver");
            properties.put(Environment.URL, "jdbc:postgresql://localhost:5432/testingAppDB");
            properties.put(Environment.USER, "root");
            properties.put(Environment.PASS, "root");
            properties.put(Environment.DIALECT, "org.hibernate.dialect.PostgreSQLDialect");

            // Настройки пула соединений
            properties.put(Environment.C3P0_MIN_SIZE, "5");
            properties.put(Environment.C3P0_MAX_SIZE, "20");
            properties.put(Environment.C3P0_TIMEOUT, "300");
            properties.put(Environment.C3P0_MAX_STATEMENTS, "50");

            // Другие настройки
            properties.put(Environment.SHOW_SQL, "true");
            properties.put(Environment.FORMAT_SQL, "true");
            properties.put(Environment.HBM2DDL_AUTO, "validate");

            // Создаем реестр сервисов с properties
            StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(properties)
                    .build();

            // Создаем метаданные из реестра сервисов
            Metadata metadata = new MetadataSources(standardRegistry)
                    .addAnnotatedClass(entity.User.class)
                    .addAnnotatedClass(entity.Test.class)
                    .addAnnotatedClass(entity.TestQuestion.class)
                    .addAnnotatedClass(entity.TestResult.class)
                    .getMetadataBuilder()
                    .build();

            // Создаем SessionFactory
            return metadata.getSessionFactoryBuilder().build();
        } catch (Exception e) {
            System.err.println("Initial SessionFactory creation failed: " + e);
            throw new ExceptionInInitializerError(e);
        }
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}