package listener;

import dao.LoginAttemptDao;
import dao.TestDao;
import dao.TestResultDao;
import dao.UserDao;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.hibernate.SessionFactory;
import service.*;
import service.impl.*;
import util.CredentialsExtractor;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import util.HibernateSessionFactoryUtil;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

@WebListener
public class ContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {


        try {
            runLiquibaseMigrations();
            initServices(sce);
        } catch (Exception e) {
            System.err.println("Liquibase migration failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void runLiquibaseMigrations() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found", e);
        }

        try (InputStream input = getClass().getClassLoader().getResourceAsStream("liquibase.properties")) {
            Properties properties = new Properties();
            properties.load(input);

            String url = properties.getProperty("url");
            String username = properties.getProperty("username");
            String password = properties.getProperty("password");
            String changeLogFile = properties.getProperty("changeLogFile");

            Connection connection = DriverManager.getConnection(url, username, password);

            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));

            Liquibase liquibase = new Liquibase(
                    changeLogFile,
                    new ClassLoaderResourceAccessor(),
                    database
            );

            liquibase.update(new Contexts(), new LabelExpression());
            connection.close();

        } catch (Exception e) {
            throw new RuntimeException("Error executing migrations Liquibase", e);
        }
    }

    private void initServices(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        SessionFactory sessionFactory = HibernateSessionFactoryUtil.getSessionFactory();

        CredentialsExtractor credentialsExtractor = new CredentialsExtractor();
        UserDao userDao = new UserDao();
        TestDao testDao = new TestDao();
        TestResultDao testResultDAO = new TestResultDao();
        LoginAttemptDao loginAttemptDao = new LoginAttemptDao();

        LoginAttemptServiceImpl loginAttemptService = new LoginAttemptServiceImpl(sessionFactory, loginAttemptDao);
        UserServiceImpl userServiceImpl = new UserServiceImpl(sessionFactory, userDao);
        AuthServiceImpl authServiceImpl = new AuthServiceImpl(sessionFactory, credentialsExtractor, userServiceImpl, loginAttemptService);
        TestServiceImpl testServiceImpl = new TestServiceImpl(sessionFactory, testDao);
        TestResultServiceImpl testResultServiceImpl = new TestResultServiceImpl(sessionFactory, testResultDAO);
        context.setAttribute("credentialsExtractor", credentialsExtractor);
        context.setAttribute("userService", userServiceImpl);
        context.setAttribute("authService", authServiceImpl);
        context.setAttribute("testService", testServiceImpl);
        context.setAttribute("resultService", testResultServiceImpl);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateSessionFactoryUtil.shutdown();
    }
}
